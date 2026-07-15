package com.enterprise.ems.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.enterprise.ems.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JUnit tests for the EmployeeRepository interface.
 * Uses H2 database in-memory for testing to avoid affecting production tables.
 */
@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        testEmployee = Employee.builder()
                .name("Alice Smith")
                .email("alice.smith@enterprise.com")
                .department("Engineering")
                .position("Senior Developer")
                .salary(new BigDecimal("95000.00"))
                .dateOfJoining(LocalDate.of(2023, 5, 10))
                .build();
    }

    @Test
    void testSaveEmployee() {
        Employee savedEmployee = employeeRepository.save(testEmployee);

        assertThat(savedEmployee).isNotNull();
        assertThat(savedEmployee.getId()).isPositive();
        assertThat(savedEmployee.getName()).isEqualTo("Alice Smith");
    }

    @Test
    void testFindByEmail() {
        employeeRepository.save(testEmployee);

        Optional<Employee> foundEmployee = employeeRepository.findByEmail("alice.smith@enterprise.com");

        assertThat(foundEmployee).isPresent();
        assertThat(foundEmployee.get().getName()).isEqualTo("Alice Smith");
    }

    @Test
    void testExistsByEmail() {
        employeeRepository.save(testEmployee);

        Boolean exists = employeeRepository.existsByEmail("alice.smith@enterprise.com");
        Boolean notExists = employeeRepository.existsByEmail("bob.jones@enterprise.com");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    void testFindByNameContainingIgnoreCaseOrEmailContainingIgnoreCase() {
        employeeRepository.save(testEmployee);

        Pageable pageable = PageRequest.of(0, 5);
        
        // Search by partial department name
        Page<Employee> searchPage = employeeRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrPositionContainingIgnoreCase(
                        "eng", "eng", "eng", "eng", pageable
                );

        assertThat(searchPage.getContent()).hasSize(1);
        assertThat(searchPage.getContent().get(0).getName()).isEqualTo("Alice Smith");
    }
}
