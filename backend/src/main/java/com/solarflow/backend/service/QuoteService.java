package com.solarflow.backend.service;

import com.solarflow.backend.dto.quote.*;
import com.solarflow.backend.entity.*;
import com.solarflow.backend.exception.ResourceNotFoundException;
import com.solarflow.backend.repository.CustomerRepository;
import com.solarflow.backend.repository.ProjectRepository;
import com.solarflow.backend.repository.QuoteItemRepository;
import com.solarflow.backend.repository.QuoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final QuoteItemRepository quoteItemRepository;
    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;

    public QuoteService(
            QuoteRepository quoteRepository,
            QuoteItemRepository quoteItemRepository,
            CustomerRepository customerRepository,
            ProjectRepository projectRepository) {
        this.quoteRepository = quoteRepository;
        this.quoteItemRepository = quoteItemRepository;
        this.customerRepository = customerRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public Page<QuoteResponse> getAllQuotes(Long customerId, Long projectId, QuoteStatus status, Pageable pageable) {
        return quoteRepository.findAllWithFilters(customerId, projectId, status, pageable)
                .map(QuoteResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> getAllQuotes() {
        return quoteRepository.findAll().stream()
                .map(QuoteResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuoteResponse getQuoteById(Long id) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found with id: " + id));
        return QuoteResponse.fromEntity(quote);
    }

    public QuoteResponse createQuote(CreateQuoteRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        validateDates(request.getQuoteDate(), request.getExpirationDate());

        Quote quote = new Quote();
        quote.setCustomer(customer);
        quote.setProject(project);
        quote.setQuoteDate(request.getQuoteDate() != null ? request.getQuoteDate() : LocalDate.now());
        quote.setExpirationDate(request.getExpirationDate());
        quote.setStatus(request.getStatus() != null ? request.getStatus() : QuoteStatus.DRAFT);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (CreateQuoteItemRequest itemReq : request.getItems()) {
                QuoteItem item = new QuoteItem(quote, itemReq.getDescription(), itemReq.getQuantity(), itemReq.getUnitPrice());
                quote.addItem(item);
            }
        }

        recalculateTotals(quote);
        Quote saved = quoteRepository.save(quote);
        return QuoteResponse.fromEntity(saved);
    }

    public QuoteResponse updateQuote(Long id, UpdateQuoteRequest request) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found with id: " + id));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            validateProjectBelongsToCustomer(project, customer);
        }

        validateDates(request.getQuoteDate(), request.getExpirationDate());

        quote.setCustomer(customer);
        quote.setProject(project);
        if (request.getQuoteDate() != null) {
            quote.setQuoteDate(request.getQuoteDate());
        }
        quote.setExpirationDate(request.getExpirationDate());
        if (request.getStatus() != null) {
            quote.setStatus(request.getStatus());
        }

        recalculateTotals(quote);
        Quote updated = quoteRepository.save(quote);
        return QuoteResponse.fromEntity(updated);
    }

    public void deleteQuote(Long id) {
        if (!quoteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Quote not found with id: " + id);
        }
        quoteRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<QuoteItemResponse> getQuoteItems(Long quoteId) {
        if (!quoteRepository.existsById(quoteId)) {
            throw new ResourceNotFoundException("Quote not found with id: " + quoteId);
        }
        return quoteItemRepository.findByQuoteId(quoteId).stream()
                .map(QuoteItemResponse::fromEntity)
                .toList();
    }

    public QuoteItemResponse addQuoteItem(Long quoteId, CreateQuoteItemRequest request) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found with id: " + quoteId));

        QuoteItem item = new QuoteItem(quote, request.getDescription(), request.getQuantity(), request.getUnitPrice());
        quote.addItem(item);

        recalculateTotals(quote);
        quoteRepository.save(quote);
        return QuoteItemResponse.fromEntity(item);
    }

    public QuoteItemResponse updateQuoteItem(Long quoteId, Long itemId, UpdateQuoteItemRequest request) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found with id: " + quoteId));

        QuoteItem item = quoteItemRepository.findByIdAndQuoteId(itemId, quoteId)
                .orElseThrow(() -> new ResourceNotFoundException("QuoteItem not found with id: " + itemId + " for quote: " + quoteId));

        item.setDescription(request.getDescription());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.calculateSubtotal();

        recalculateTotals(quote);
        quoteRepository.save(quote);
        return QuoteItemResponse.fromEntity(item);
    }

    public void removeQuoteItem(Long quoteId, Long itemId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found with id: " + quoteId));

        QuoteItem item = quoteItemRepository.findByIdAndQuoteId(itemId, quoteId)
                .orElseThrow(() -> new ResourceNotFoundException("QuoteItem not found with id: " + itemId + " for quote: " + quoteId));

        quote.removeItem(item);
        recalculateTotals(quote);
        quoteRepository.save(quote);
    }

    public void recalculateTotals(Quote quote) {
        BigDecimal subtotal = BigDecimal.ZERO;
        if (quote.getItems() != null) {
            for (QuoteItem item : quote.getItems()) {
                if (item.getQuantity() != null && item.getUnitPrice() != null) {
                    BigDecimal itemSub = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                            .setScale(2, RoundingMode.HALF_UP);
                    item.setSubtotal(itemSub);
                    subtotal = subtotal.add(itemSub);
                }
            }
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        quote.setSubtotal(subtotal);
        quote.setTotal(subtotal); // No taxes/discounts in this phase
    }

    private void validateDates(LocalDate quoteDate, LocalDate expirationDate) {
        if (quoteDate != null && expirationDate != null && expirationDate.isBefore(quoteDate)) {
            throw new IllegalArgumentException("Expiration date cannot be prior to quote date");
        }
    }

    private void validateProjectBelongsToCustomer(Project project, Customer customer) {
        if (project.getCustomer() == null || !project.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Project does not belong to the specified customer");
        }
    }
}

