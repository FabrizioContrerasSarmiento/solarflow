package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    boolean existsBySku(String sku);
    Optional<Product> findByIdAndActiveTrue(Long id);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true AND p.stock <= p.minimumStock")
    long countLowStockProducts();
}
