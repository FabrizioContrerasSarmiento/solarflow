package com.solarflow.backend.controller;

import com.solarflow.backend.dto.material.AddProjectMaterialRequest;
import com.solarflow.backend.dto.material.ProjectMaterialResponse;
import com.solarflow.backend.dto.material.UpdateProjectMaterialRequest;
import com.solarflow.backend.dto.project.CreateProjectRequest;
import com.solarflow.backend.dto.project.ProjectHistoryResponse;
import com.solarflow.backend.dto.project.ProjectResponse;
import com.solarflow.backend.dto.project.UpdateProjectRequest;
import com.solarflow.backend.entity.ProjectStatus;
import com.solarflow.backend.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long responsibleUserId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(projectService.getAllProjects(status, customerId, responsibleUserId, search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        ProjectResponse response = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ProjectResponse> updateProjectStatus(@PathVariable Long id, @RequestParam ProjectStatus status) {
        return ResponseEntity.ok(projectService.updateProjectStatus(id, status));
    }

    @PatchMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ProjectResponse> updateProjectProgress(@PathVariable Long id, @RequestParam Integer progress) {
        return ResponseEntity.ok(projectService.updateProjectProgress(id, progress));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/materials")
    public ResponseEntity<List<ProjectMaterialResponse>> getProjectMaterials(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectMaterials(id));
    }

    @PostMapping("/{id}/materials")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ProjectMaterialResponse> addProjectMaterial(
            @PathVariable Long id,
            @Valid @RequestBody AddProjectMaterialRequest request) {
        ProjectMaterialResponse response = projectService.addProjectMaterial(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}/materials/{materialId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ProjectMaterialResponse> updateProjectMaterial(
            @PathVariable Long id,
            @PathVariable Long materialId,
            @Valid @RequestBody UpdateProjectMaterialRequest request) {
        return ResponseEntity.ok(projectService.updateProjectMaterial(id, materialId, request));
    }

    @DeleteMapping("/{id}/materials/{materialId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> removeProjectMaterial(@PathVariable Long id, @PathVariable Long materialId) {
        projectService.removeProjectMaterial(id, materialId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ProjectHistoryResponse> getProjectHistory(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectHistory(id));
    }
}
