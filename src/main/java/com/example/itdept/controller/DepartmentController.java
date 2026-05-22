package com.example.itdept.controller;

import com.example.itdept.dto.DepartmentRequest;
import com.example.itdept.dto.DepartmentResponse;
import com.example.itdept.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Departments", description = "Manage IT departments")
public class DepartmentController {

    private static final Logger log = LoggerFactory.getLogger(DepartmentController.class);
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    @Operation(
        summary = "List all departments",
        description = "Returns all IT departments with employee share percentages. Requires authentication."
    )
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments() {
        log.info("GET /api/departments");
        return ResponseEntity.ok(departmentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @Parameter(description = "Department ID") @PathVariable Long id) {
        log.info("GET /api/departments/{}", id);
        return ResponseEntity.ok(departmentService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Create a new department",
        description = "**ADMIN only.** Creates an IT department with the provided details."
    )
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        log.info("POST /api/departments — name={}", request.getName());
        DepartmentResponse created = departmentService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Update a department",
        description = "**ADMIN only.** Fully replaces the department record."
    )
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @Parameter(description = "Department ID") @PathVariable Long id,
            @Valid @RequestBody DepartmentRequest request) {
        log.info("PUT /api/departments/{}", id);
        return ResponseEntity.ok(departmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Delete a department",
        description = "**ADMIN only.** Permanently removes the department."
    )
    public ResponseEntity<Void> deleteDepartment(
            @Parameter(description = "Department ID") @PathVariable Long id) {
        log.info("DELETE /api/departments/{}", id);
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
