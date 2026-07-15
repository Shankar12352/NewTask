package com.enterprise.ems.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.enterprise.ems.entity.Employee;

import java.util.Optional;

/**
 * Repository interface for Employee entity database operations.
 * Extends JpaSpecificationExecutor to support dynamic criteria-based search filtering.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    /**
     * Find an employee by their email address.
     *
     * @param email The employee email
     * @return An Optional containing the Employee if found, or empty.
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Check if an employee exists with the given email.
     *
     * @param email The email to check
     * @return true if email exists, false otherwise
     */
    Boolean existsByEmail(String email);

    /**
     * Standard pageable search query matching name, email, department, or position.
     */
    Page<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrPositionContainingIgnoreCase(
            String name, String email, String department, String position, Pageable pageable);
}
