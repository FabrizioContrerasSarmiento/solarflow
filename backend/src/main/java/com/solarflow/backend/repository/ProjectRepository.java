package com.solarflow.backend.repository;

import com.solarflow.backend.entity.Project;
import com.solarflow.backend.entity.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByCustomerId(Long customerId);

    boolean existsByResponsibleUserId(Long responsibleUserId);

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

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status IN (com.solarflow.backend.entity.ProjectStatus.IN_PROGRESS, com.solarflow.backend.entity.ProjectStatus.PLANNED, com.solarflow.backend.entity.ProjectStatus.PAUSED) AND p.createdAt >= :startDate AND p.createdAt <= :endDate")
    long countActiveProjects(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = com.solarflow.backend.entity.ProjectStatus.COMPLETED AND p.createdAt >= :startDate AND p.createdAt <= :endDate")
    long countCompletedProjects(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countProjectsGroupedByStatus();
}
