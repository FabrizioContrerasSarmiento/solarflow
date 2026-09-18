package com.solarflow.backend.service;

import com.solarflow.backend.dto.customer.CreateCustomerRequest;
import com.solarflow.backend.dto.customer.CustomerHistoryResponse;
import com.solarflow.backend.dto.customer.CustomerResponse;
import com.solarflow.backend.dto.customer.UpdateCustomerRequest;
import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.dto.sale.SaleResponse;
import com.solarflow.backend.entity.Customer;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.SaleRepository;
import com.solarflow.backend.webhook.dto.CustomerCreatedData;
import com.solarflow.backend.webhook.event.CustomerCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;
    private final SaleRepository saleRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CustomerService(
            CustomerRepository customerRepository,
            ProjectRepository projectRepository,
            SaleRepository saleRepository,
            ApplicationEventPublisher eventPublisher) {
        this.customerRepository = customerRepository;
        this.projectRepository = projectRepository;
        this.saleRepository = saleRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(Boolean active, String search, Pageable pageable) {
        return customerRepository.findAllWithFilters(active, search, pageable)
                .map(CustomerResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return CustomerResponse.fromEntity(customer);
    }

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (request.getEmail() != null && customerRepository.existsByEmail(request.getEmail())) {
            throw new ResourceConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        if (request.getTaxId() != null && !request.getTaxId().isBlank() && customerRepository.existsByTaxId(request.getTaxId())) {
            throw new ResourceConflictException("Customer with taxId '" + request.getTaxId() + "' already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setTaxId(request.getTaxId());
        customer.setActive(true);

        Customer saved = customerRepository.save(customer);

        CustomerCreatedData eventData = new CustomerCreatedData(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                saved.getPhone(),
                saved.getTaxId(),
                saved.isActive() ? "ACTIVE" : "INACTIVE"
        );
        eventPublisher.publishEvent(new CustomerCreatedEvent(eventData));

        return CustomerResponse.fromEntity(saved);
    }

    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        if (request.getEmail() != null && !customer.getEmail().equalsIgnoreCase(request.getEmail()) && customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new ResourceConflictException("Customer with email '" + request.getEmail() + "' already exists");
        }

        if (request.getTaxId() != null && !request.getTaxId().isBlank()
                && (customer.getTaxId() == null || !customer.getTaxId().equalsIgnoreCase(request.getTaxId()))
                && customerRepository.existsByTaxIdAndIdNot(request.getTaxId(), id)) {
            throw new ResourceConflictException("Customer with taxId '" + request.getTaxId() + "' already exists");
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setTaxId(request.getTaxId());
        if (request.getActive() != null) {
            customer.setActive(request.getActive());
        }

        Customer updated = customerRepository.save(customer);
        return CustomerResponse.fromEntity(updated);
    }

    public CustomerResponse deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        customer.setActive(false);
        Customer updated = customerRepository.save(customer);
        return CustomerResponse.fromEntity(updated);
    }

    public void deleteCustomer(Long id) {
        deactivateCustomer(id);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getCustomerProjects(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        return projectRepository.findByCustomerId(id).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerHistoryResponse getCustomerHistory(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        List<ProjectResponse> projects = projectRepository.findByCustomerId(id).stream()
                .map(ProjectResponse::fromEntity)
                .toList();

        List<SaleResponse> sales = saleRepository.findByCustomerId(id).stream()
                .map(SaleResponse::fromEntity)
                .toList();

        BigDecimal totalSalesAmount = sales.stream()
                .map(SaleResponse::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CustomerHistoryResponse(
                customer.getId(),
                customer.getName(),
                sales.size(),
                totalSalesAmount,
                projects.size(),
                sales,
                projects
        );
    }
}
