package com.enterprise.ems.service;

import org.springframework.data.domain.Page;
import com.enterprise.ems.dto.ApiResponse;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;

/**
 * Service interface defining operations for Employee management.
 */
public interface EmployeeService {

    /**
     * Creates and persists a new employee record.
     *
     * @param requestDTO Details of the employee to create
     * @return ApiResponse containing the created employee's details
     */
    ApiResponse<EmployeeResponseDTO> createEmployee(EmployeeRequestDTO requestDTO);

    /**
     * Updates an existing employee record.
     *
     * @param id         The employee record identifier
     * @param requestDTO Updated details of the employee
     * @return ApiResponse containing the updated employee's details
     */
    ApiResponse<EmployeeResponseDTO> updateEmployee(Long id, EmployeeRequestDTO requestDTO);

    /**
     * Deletes an employee record from the database.
     *
     * @param id The employee record identifier to delete
     * @return ApiResponse detailing status of the deletion
     */
    ApiResponse<String> deleteEmployee(Long id);

    /**
     * Retrieves a single employee record by its identifier.
     *
     * @param id The employee identifier
     * @return ApiResponse containing the employee details
     */
    ApiResponse<EmployeeResponseDTO> getEmployeeById(Long id);

    /**
     * Retrieves employees with support for pagination, sorting, and field-based filtering.
     *
     * @param page       Page number (0-indexed)
     * @param size       Page size
     * @param sortBy     Sort field name
     * @param direction  Sort direction (asc/desc)
     * @param department Optional department filter
     * @param position   Optional position filter
     * @return ApiResponse containing page of employees
     */
    ApiResponse<Page<EmployeeResponseDTO>> getEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department,
            String position
    );

    /**
     * Performs a text-based search across Name, Email, Department, and Position fields.
     *
     * @param query     Search query keyword
     * @param page      Page number
     * @param size      Page size
     * @param sortBy    Sort field name
     * @param direction Sort direction
     * @return ApiResponse containing matched page of employees
     */
    ApiResponse<Page<EmployeeResponseDTO>> searchEmployees(
            String query,
            int page,
            int size,
            String sortBy,
            String direction
    );
}
