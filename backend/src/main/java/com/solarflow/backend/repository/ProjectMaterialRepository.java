package com.solarflow.backend.repository;

import com.solarflow.backend.entity.ProjectMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMaterialRepository extends JpaRepository<ProjectMaterial, Long> {

    List<ProjectMaterial> findByProjectId(Long projectId);

    Optional<ProjectMaterial> findByIdAndProjectId(Long id, Long projectId);
}

