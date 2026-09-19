package com.solarflow.backend.service;

import com.solarflow.backend.dto.payment.CreatePaymentRequest;
import com.solarflow.backend.dto.payment.PaymentResponse;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.InvoiceRepository;
import com.solarflow.backend.repository.PaymentRepository;
import com.solarflow.backend.webhook.dto.PaymentRegisteredData;
import com.solarflow.backend.webhook.event.PaymentRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            InvoiceService invoiceService,
            ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getInvoicePayments(Long invoiceId) {
        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResourceNotFoundException("Invoice not found with id: " + invoiceId);
        }
        return paymentRepository.findByInvoiceId(invoiceId).stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt")).stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    public PaymentResponse addPayment(Long invoiceId, CreatePaymentRequest request) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + invoiceId));

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot record payment for a CANCELLED invoice");
        }

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        BigDecimal currentPaid = invoiceService.getPaidAmount(invoiceId);
        BigDecimal remaining = invoice.getAmount().subtract(currentPaid);

        if (request.getAmount().compareTo(remaining) > 0) {
            throw new IllegalArgumentException("Payment amount of " + request.getAmount() + " exceeds remaining invoice balance of " + remaining);
        }

        Payment payment = new Payment(
                invoice,
                request.getAmount(),
                request.getPaymentDate(),
                request.getMethod(),
                PaymentStatus.COMPLETED
        );

        Payment saved = paymentRepository.save(payment);
        invoiceService.updateInvoiceStatusBasedOnPayments(invoice);

        PaymentRegisteredData eventData = new PaymentRegisteredData(
                saved.getId(),
                saved.getInvoice() != null ? saved.getInvoice().getId() : null,
                saved.getAmount(),
                saved.getPaymentDate() != null ? saved.getPaymentDate().toLocalDate() : null,
                saved.getStatus() != null ? saved.getStatus().name() : null
        );
        eventPublisher.publishEvent(new PaymentRegisteredEvent(eventData));

        return PaymentResponse.fromEntity(saved);
    }
}

