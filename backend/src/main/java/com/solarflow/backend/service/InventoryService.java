package com.solarflow.backend.service;

import com.solarflow.backend.dto.inventory.CreateInventoryMovementRequest;
import com.solarflow.backend.dto.inventory.InventoryMovementResponse;
import com.solarflow.backend.dto.product.ProductResponse;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.*;
import jakarta.persistence.criteria.Predicate;
import com.solarflow.backend.webhook.dto.LowStockData;
import com.solarflow.backend.webhook.event.LowStockEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class InventoryService {

    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher eventPublisher;

    public InventoryService(InventoryMovementRepository inventoryMovementRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository,
                            ProjectRepository projectRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.eventPublisher = eventPublisher;
    }

    public InventoryMovementResponse createMovement(CreateInventoryMovementRequest request, String currentUserEmail) {
        if (request.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        if (request.getQuantity() == null) {
            throw new IllegalArgumentException("Quantity is required");
        }
        if (request.getType() == null) {
            throw new IllegalArgumentException("Movement type is required");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (!product.isActive()) {
            throw new ResourceConflictException("Cannot perform inventory movement on inactive product");
        }

        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
        }

        int previousStock = product.getStock() != null ? product.getStock() : 0;
        int newStock;

        switch (request.getType()) {
            case IN -> {
                if (request.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Quantity for IN movement must be greater than 0");
                }
                newStock = previousStock + request.getQuantity();
            }
            case OUT -> {
                if (request.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Quantity for OUT movement must be greater than 0");
                }
                if (previousStock < request.getQuantity()) {
                    throw new ResourceConflictException("Insufficient stock for product. Available: " + previousStock + ", requested: " + request.getQuantity());
                }
                newStock = previousStock - request.getQuantity();
            }
            case ADJUSTMENT -> {
                if (request.getQuantity() < 0) {
                    throw new IllegalArgumentException("Quantity for ADJUSTMENT movement cannot be negative");
                }
                newStock = request.getQuantity();
            }
            default -> throw new IllegalArgumentException("Unsupported movement type: " + request.getType());
        }

        product.setStock(newStock);
        productRepository.save(product);

        int minStock = product.getMinimumStock() != null ? product.getMinimumStock() : 0;
        if (newStock <= minStock && previousStock > minStock) {
            LowStockData lowStockData = new LowStockData(
                    product.getId(),
                    product.getName(),
                    newStock,
                    minStock,
                    product.getCategory() != null ? product.getCategory().getId() : null
            );
            eventPublisher.publishEvent(new LowStockEvent(lowStockData));
        }

        LocalDateTime movementDate = request.getMovementDate() != null ? request.getMovementDate() : LocalDateTime.now();

        InventoryMovement movement = new InventoryMovement(
                product,
                request.getQuantity(),
                request.getType(),
                movementDate,
                user,
                project,
                request.getReason(),
                previousStock,
                newStock
        );

        InventoryMovement saved = inventoryMovementRepository.save(movement);
        return InventoryMovementResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponse> getMovements(Long productId,
                                                       InventoryMovementType type,
                                                       Long userId,
                                                       Long projectId,
                                                       LocalDateTime startDate,
                                                       LocalDateTime endDate,
                                                       String search,
                                                       Pageable pageable) {
        Specification<InventoryMovement> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (productId != null) {
                predicates.add(cb.equal(root.get("product").get("id"), productId));
            }

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }

            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }

            if (projectId != null) {
                predicates.add(cb.equal(root.get("project").get("id"), projectId));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("movementDate"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("movementDate"), endDate));
            }

            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate reasonLike = cb.like(cb.lower(root.get("reason")), searchPattern);
                Predicate prodNameLike = cb.like(cb.lower(root.get("product").get("name")), searchPattern);
                predicates.add(cb.or(reasonLike, prodNameLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return inventoryMovementRepository.findAll(spec, pageable).map(InventoryMovementResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public InventoryMovementResponse getMovementById(Long id) {
        InventoryMovement movement = inventoryMovementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory movement not found with id: " + id));
        return InventoryMovementResponse.fromEntity(movement);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getLowStockProducts(Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("active"), true));
            predicates.add(cb.lessThanOrEqualTo(root.get("stock"), root.get("minimumStock")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec, pageable).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponse> getProductMovements(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return inventoryMovementRepository.findByProductIdOrderByMovementDateDesc(productId, pageable)
                .map(InventoryMovementResponse::fromEntity);
    }
}

