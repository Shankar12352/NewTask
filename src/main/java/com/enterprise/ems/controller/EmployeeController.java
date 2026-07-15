package com.enterprise.ems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.enterprise.ems.dto.ApiResponse;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;
import com.enterprise.ems.service.EmployeeService;

/**
 * REST controller for executing CRUD operations on employee records.
 * Secured with Spring Security Role-Based Access Control (@PreAuthorize).
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*", maxAge = 3600)
@SecurityRequirement(name = "bearerAuth") // Connects to security schema configured in SwaggerConfig
@Tag(name = "Employee Management", description = "CRUD APIs for employee records with pagination, sorting, and dynamic filtering")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    private final EmployeeService employeeService;

    // Constructor Injection (Safe, explicit, follows SOLID principles)
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Creates a new employee record. Restricted to users with ADMIN role.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new employee (ADMIN ONLY)", description = "Adds a new employee to the system. Restricted to administrators.")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> createEmployee(@Valid @RequestBody EmployeeRequestDTO requestDTO) {
        logger.info("Received request to create employee: {} ({})", requestDTO.getName(), requestDTO.getEmail());
        ApiResponse<EmployeeResponseDTO> response = employeeService.createEmployee(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Updates an existing employee record. Restricted to users with ADMIN role.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing employee (ADMIN ONLY)", description = "Modifies the employee details in the system. Restricted to administrators.")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {
        logger.info("Received request to update employee with ID: {}", id);
        ApiResponse<EmployeeResponseDTO> response = employeeService.updateEmployee(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an employee record from the system. Restricted to users with ADMIN role.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an employee (ADMIN ONLY)", description = "Permanently removes an employee from the system database. Restricted to administrators.")
    public ResponseEntity<ApiResponse<String>> deleteEmployee(@PathVariable Long id) {
        logger.info("Received request to delete employee with ID: {}", id);
        ApiResponse<String> response = employeeService.deleteEmployee(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves an employee record by their database ID. Accessible to USER and ADMIN roles.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "Get employee details by ID", description = "Retrieves information for a single employee. Accessible by USER and ADMIN roles.")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeById(@PathVariable Long id) {
        logger.info("Received request to retrieve employee with ID: {}", id);
        ApiResponse<EmployeeResponseDTO> response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lists employees with advanced pagination, sorting, field-based filtering, and global query search.
     * Accessible to USER and ADMIN roles.
     */
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(summary = "List employees with filters and search", description = "Returns a paginated list of employees. Supports sorting, filtering by department/position, or global text search.")
    public ResponseEntity<ApiResponse<Page<EmployeeResponseDTO>>> listEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String search) {

        logger.info("Received request to list employees: page={}, size={}, sortBy={}, direction={}", page, size, sortBy, direction);

        ApiResponse<Page<EmployeeResponseDTO>> response;

        // Perform text search if keyword query is supplied, otherwise perform criteria filter lookup
        if (search != null && !search.isBlank()) {
            response = employeeService.searchEmployees(search, page, size, sortBy, direction);
        } else {
            response = employeeService.getEmployees(page, size, sortBy, direction, department, position);
        }

        return ResponseEntity.ok(response);
    }
}
