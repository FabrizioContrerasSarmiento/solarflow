package com.solarflow.backend.repository;

import com.solarflow.backend.entity.QuoteItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuoteItemRepository extends JpaRepository<QuoteItem, Long> {

    List<QuoteItem> findByQuoteId(Long quoteId);

    Optional<QuoteItem> findByIdAndQuoteId(Long id, Long quoteId);
}

