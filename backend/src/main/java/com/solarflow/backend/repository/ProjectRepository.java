package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Project;
import com.solarflow.backend.entity.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByCustomerId(Long customerId);

    @Query("SELECT p FROM Project p WHERE " +
            "(:status IS NULL OR p.status = :status) AND " +
            "(:customerId IS NULL OR p.customer.id = :customerId) AND " +
            "(:responsibleUserId IS NULL OR p.responsibleUser.id = :responsibleUserId) AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Project> findAllWithFilters(
            @Param("status") ProjectStatus status,
            @Param("customerId") Long customerId,
            @Param("responsibleUserId") Long responsibleUserId,
            @Param("search") String search,
            Pageable pageable);
}
