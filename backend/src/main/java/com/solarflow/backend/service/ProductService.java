package com.solarflow.backend.service;

import com.solarflow.backend.dto.product.CreateProductRequest;
import com.solarflow.backend.dto.product.ProductResponse;
import com.solarflow.backend.dto.product.StockResponse;
import com.solarflow.backend.dto.product.UpdateProductRequest;
import com.solarflow.backend.entity.Category;
import com.solarflow.backend.entity.Product;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.CategoryRepository;
import com.solarflow.backend.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import com.solarflow.backend.webhook.dto.LowStockData;
import com.solarflow.backend.webhook.event.LowStockEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(String search, Long categoryId, Boolean active, Boolean lowStock, Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate nameLike = cb.like(cb.lower(root.get("name")), searchPattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), searchPattern);
                Predicate skuLike = cb.like(cb.lower(root.get("sku")), searchPattern);
                predicates.add(cb.or(nameLike, descLike, skuLike));
            }

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }

            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            if (Boolean.TRUE.equals(lowStock)) {
                predicates.add(cb.lessThanOrEqualTo(root.get("stock"), root.get("minimumStock")));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec, pageable).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ProductResponse.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public StockResponse getProductStock(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return StockResponse.fromEntity(product);
    }

    public ProductResponse createProduct(CreateProductRequest request) {
        if (request.getMinimumStock() != null && request.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative");
        }
        if (request.getStock() != null && request.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        if (request.getPrice() != null && request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        if (productRepository.existsBySku(request.getSku())) {
            throw new ResourceConflictException("Product with SKU '" + request.getSku() + "' already exists");
        }

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setMinimumStock(request.getMinimumStock());
        product.setCategory(category);
        product.setActive(true);

        Product saved = productRepository.save(product);

        checkAndPublishLowStock(saved, null, null);

        return ProductResponse.fromEntity(saved);
    }

    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        int oldStock = product.getStock() != null ? product.getStock() : 0;
        int oldMinStock = product.getMinimumStock() != null ? product.getMinimumStock() : 0;

        if (request.getMinimumStock() != null && request.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative");
        }
        if (request.getStock() != null && request.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        if (request.getPrice() != null && request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        if (!product.getSku().equalsIgnoreCase(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new ResourceConflictException("Product with SKU '" + request.getSku() + "' already exists");
        }

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setMinimumStock(request.getMinimumStock());
        product.setCategory(category);

        Product updated = productRepository.save(product);

        checkAndPublishLowStock(updated, oldStock, oldMinStock);

        return ProductResponse.fromEntity(updated);
    }

    private void checkAndPublishLowStock(Product product, Integer oldStock, Integer oldMinStock) {
        int currentStock = product.getStock() != null ? product.getStock() : 0;
        int minStock = product.getMinimumStock() != null ? product.getMinimumStock() : 0;

        boolean wasLow = oldStock != null && oldMinStock != null && oldStock <= oldMinStock;
        boolean isLow = currentStock <= minStock;

        if (isLow && !wasLow) {
            LowStockData lowStockData = new LowStockData(
                    product.getId(),
                    product.getName(),
                    currentStock,
                    minStock,
                    product.getCategory() != null ? product.getCategory().getId() : null
            );
            eventPublisher.publishEvent(new LowStockEvent(lowStockData));
        }
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        product.setActive(false);
        productRepository.save(product);
    }
}
