package com.solarflow.backend.service;

import com.solarflow.backend.dto.sale.CreateSaleRequest;
import com.solarflow.backend.dto.sale.SaleResponse;
import com.solarflow.backend.dto.sale.UpdateSaleRequest;
import com.solarflow.backend.entity.Customer;
import com.solarflow.backend.entity.Project;
import com.solarflow.backend.entity.Sale;
import com.solarflow.backend.entity.SaleStatus;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.SaleRepository;
import com.solarflow.backend.webhook.dto.SaleCreatedData;
import com.solarflow.backend.webhook.event.SaleCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SaleService {

    private final SaleRepository saleRepository;
    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;
    private final ApplicationEventPublisher eventPublisher;

    public SaleService(SaleRepository saleRepository, CustomerRepository customerRepository, ProjectRepository projectRepository, ApplicationEventPublisher eventPublisher) {
        this.saleRepository = saleRepository;
        this.customerRepository = customerRepository;
        this.projectRepository = projectRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> getAllSales(Long customerId, Long projectId, SaleStatus status, Pageable pageable) {
        return saleRepository.findAllWithFilters(customerId, projectId, status, pageable)
                .map(SaleResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> getAllSales() {
        return saleRepository.findAll().stream()
                .map(SaleResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
        return SaleResponse.fromEntity(sale);
    }

    public SaleResponse createSale(CreateSaleRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setProject(project);
        sale.setAmount(request.getAmount());
        sale.setStatus(request.getStatus());
        sale.setSaleDate(request.getSaleDate());

        Sale saved = saleRepository.save(sale);

        SaleCreatedData eventData = new SaleCreatedData(
                saved.getId(),
                saved.getCustomer() != null ? saved.getCustomer().getId() : null,
                saved.getProject() != null ? saved.getProject().getId() : null,
                saved.getAmount(),
                saved.getSaleDate() != null ? saved.getSaleDate().toLocalDate() : null,
                saved.getStatus() != null ? saved.getStatus().name() : null
        );
        eventPublisher.publishEvent(new SaleCreatedEvent(eventData));

        return SaleResponse.fromEntity(saved);
    }

    public SaleResponse updateSale(Long id, UpdateSaleRequest request) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        sale.setCustomer(customer);
        sale.setProject(project);
        sale.setAmount(request.getAmount());
        sale.setStatus(request.getStatus());
        if (request.getSaleDate() != null) {
            sale.setSaleDate(request.getSaleDate());
        }

        Sale updated = saleRepository.save(sale);
        return SaleResponse.fromEntity(updated);
    }

    public void deleteSale(Long id) {
        if (!saleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sale not found with id: " + id);
        }
        saleRepository.deleteById(id);
    }

    private void validateProjectBelongsToCustomer(Project project, Customer customer) {
        if (project.getCustomer() == null || !project.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Project does not belong to the specified customer");
        }
    }
}
