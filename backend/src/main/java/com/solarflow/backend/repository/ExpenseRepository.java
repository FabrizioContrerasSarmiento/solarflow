package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("SELECT e FROM Expense e WHERE " +
            "e.active = true AND " +
            "(:categoryId IS NULL OR e.category.id = :categoryId) AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(e.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Expense> findAllWithFilters(
            @Param("categoryId") Long categoryId,
            @Param("search") String search,
            Pageable pageable);
}
