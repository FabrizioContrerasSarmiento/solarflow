package com.solarflow.backend.service;

import com.solarflow.backend.dto.invoice.*;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceConflictException;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;
    private final SaleRepository saleRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            CustomerRepository customerRepository,
            ProjectRepository projectRepository,
            SaleRepository saleRepository) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.projectRepository = projectRepository;
        this.saleRepository = saleRepository;
    }

    @Transactional(readOnly = true)
    public Page<InvoiceResponse> getAllInvoices(Long customerId, InvoiceStatus status, Pageable pageable) {
        return invoiceRepository.findAllWithFilters(customerId, status, pageable)
                .map(inv -> InvoiceResponse.fromEntity(inv, getPaidAmount(inv.getId())));
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(inv -> InvoiceResponse.fromEntity(inv, getPaidAmount(inv.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
        return InvoiceResponse.fromEntity(invoice, getPaidAmount(id));
    }

    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        Sale sale = null;
        if (request.getSaleId() != null) {
            sale = saleRepository.findById(request.getSaleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + request.getSaleId()));
        }

        validateDates(request.getIssueDate(), request.getDueDate());

        String invNumber = request.getNumber();
        if (invNumber == null || invNumber.isBlank()) {
            invNumber = generateUniqueInvoiceNumber();
        } else if (invoiceRepository.existsByNumber(invNumber)) {
            throw new ResourceConflictException("Invoice number '" + invNumber + "' already exists");
        }

        Invoice invoice = new Invoice();
        invoice.setNumber(invNumber);
        invoice.setCustomer(customer);
        invoice.setProject(project);
        invoice.setSale(sale);
        invoice.setAmount(request.getAmount());
        invoice.setIssueDate(request.getIssueDate() != null ? request.getIssueDate() : LocalDate.now());
        invoice.setDueDate(request.getDueDate());
        invoice.setStatus(request.getStatus() != null ? request.getStatus() : InvoiceStatus.ISSUED);

        Invoice saved = invoiceRepository.save(invoice);
        return InvoiceResponse.fromEntity(saved, BigDecimal.ZERO);
    }

    public InvoiceResponse updateInvoice(Long id, UpdateInvoiceRequest request) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        Sale sale = null;
        if (request.getSaleId() != null) {
            sale = saleRepository.findById(request.getSaleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + request.getSaleId()));
        }

        validateDates(request.getIssueDate(), request.getDueDate());

        if (request.getNumber() != null && !request.getNumber().isBlank()
                && !invoice.getNumber().equalsIgnoreCase(request.getNumber())
                && invoiceRepository.existsByNumberAndIdNot(request.getNumber(), id)) {
            throw new ResourceConflictException("Invoice number '" + request.getNumber() + "' already exists");
        }

        if (request.getNumber() != null && !request.getNumber().isBlank()) {
            invoice.setNumber(request.getNumber());
        }
        invoice.setCustomer(customer);
        invoice.setProject(project);
        invoice.setSale(sale);
        invoice.setAmount(request.getAmount());
        if (request.getIssueDate() != null) {
            invoice.setIssueDate(request.getIssueDate());
        }
        invoice.setDueDate(request.getDueDate());
        if (request.getStatus() != null) {
            invoice.setStatus(request.getStatus());
        }

        Invoice updated = invoiceRepository.save(invoice);
        return InvoiceResponse.fromEntity(updated, getPaidAmount(id));
    }

    public void deleteInvoice(Long id) {
        if (!invoiceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Invoice not found with id: " + id);
        }
        invoiceRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BigDecimal getPaidAmount(Long invoiceId) {
        List<Payment> payments = paymentRepository.findByInvoiceId(invoiceId);
        return payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void updateInvoiceStatusBasedOnPayments(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            return;
        }

        BigDecimal totalPaid = getPaidAmount(invoice.getId());
        BigDecimal invAmount = invoice.getAmount();

        if (totalPaid.compareTo(BigDecimal.ZERO) == 0) {
            if (invoice.getDueDate() != null && LocalDate.now().isAfter(invoice.getDueDate())) {
                invoice.setStatus(InvoiceStatus.OVERDUE);
            } else if (invoice.getStatus() != InvoiceStatus.DRAFT) {
                invoice.setStatus(InvoiceStatus.ISSUED);
            }
        } else if (totalPaid.compareTo(invAmount) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);
    }

    private String generateUniqueInvoiceNumber() {
        String candidate;
        do {
            long epochSec = System.currentTimeMillis() % 1000000;
            String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            candidate = "INV-" + LocalDate.now().getYear() + "-" + String.format("%06d", epochSec) + randomStr;
        } while (invoiceRepository.existsByNumber(candidate));
        return candidate;
    }

    private void validateDates(LocalDate issueDate, LocalDate dueDate) {
        if (issueDate != null && dueDate != null && dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be prior to issue date");
        }
    }

    private void validateProjectBelongsToCustomer(Project project, Customer customer) {
        if (project.getCustomer() == null || !project.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Project does not belong to the specified customer");
        }
    }
}

