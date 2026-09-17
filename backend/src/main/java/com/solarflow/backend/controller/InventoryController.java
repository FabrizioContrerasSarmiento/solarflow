package com.solarflow.backend.controller;

import com.solarflow.backend.dto.inventory.CreateInventoryMovementRequest;
import com.solarflow.backend.dto.inventory.InventoryMovementResponse;
import com.solarflow.backend.dto.product.ProductResponse;
import com.solarflow.backend.entity.InventoryMovementType;
import com.solarflow.backend.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<Page<InventoryMovementResponse>> getMovements(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) InventoryMovementType type,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String search,
            @PageableDefault(sort = "movementDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<InventoryMovementResponse> movements = inventoryService.getMovements(productId, type, userId, projectId, startDate, endDate, search, pageable);
        return ResponseEntity.ok(movements);
    }

    @GetMapping("/movements/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<InventoryMovementResponse> getMovementById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getMovementById(id));
    }

    @PostMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<InventoryMovementResponse> createMovement(
            @Valid @RequestBody CreateInventoryMovementRequest request,
            Authentication authentication) {
        String currentUserEmail = authentication != null ? authentication.getName() : null;
        InventoryMovementResponse response = inventoryService.createMovement(request, currentUserEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/in")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<InventoryMovementResponse> createInMovement(
            @Valid @RequestBody CreateInventoryMovementRequest request,
            Authentication authentication) {
        request.setType(InventoryMovementType.IN);
        String currentUserEmail = authentication != null ? authentication.getName() : null;
        InventoryMovementResponse response = inventoryService.createMovement(request, currentUserEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/out")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<InventoryMovementResponse> createOutMovement(
            @Valid @RequestBody CreateInventoryMovementRequest request,
            Authentication authentication) {
        request.setType(InventoryMovementType.OUT);
        String currentUserEmail = authentication != null ? authentication.getName() : null;
        InventoryMovementResponse response = inventoryService.createMovement(request, currentUserEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/adjustment")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<InventoryMovementResponse> createAdjustmentMovement(
            @Valid @RequestBody CreateInventoryMovementRequest request,
            Authentication authentication) {
        request.setType(InventoryMovementType.ADJUSTMENT);
        String currentUserEmail = authentication != null ? authentication.getName() : null;
        InventoryMovementResponse response = inventoryService.createMovement(request, currentUserEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<Page<ProductResponse>> getLowStockProducts(
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(inventoryService.getLowStockProducts(pageable));
    }

    @GetMapping("/products/{productId}/movements")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<Page<InventoryMovementResponse>> getProductMovements(
            @PathVariable Long productId,
            @PageableDefault(sort = "movementDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(inventoryService.getProductMovements(productId, pageable));
    }
}

