package com.enterprise.ems.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.enterprise.ems.dto.ApiResponse;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;
import com.enterprise.ems.entity.Employee;
import com.enterprise.ems.exception.EmployeeNotFoundException;
import com.enterprise.ems.exception.UserAlreadyExistsException;
import com.enterprise.ems.mapper.EmployeeMapper;
import com.enterprise.ems.repository.EmployeeRepository;
import com.enterprise.ems.serviceImpl.EmployeeServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Mockito-based unit tests for the EmployeeServiceImpl class.
 * Isolates service layer business logic from database dependencies.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employeeEntity;
    private EmployeeRequestDTO employeeRequest;
    private EmployeeResponseDTO employeeResponse;

    @BeforeEach
    void setUp() {
        employeeEntity = Employee.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@enterprise.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        employeeRequest = EmployeeRequestDTO.builder()
                .name("John Doe")
                .email("john.doe@enterprise.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        employeeResponse = EmployeeResponseDTO.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@enterprise.com")
                .department("Engineering")
                .position("Developer")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();
    }

    @Test
    void testCreateEmployee_Success() {
        // Given
        when(employeeRepository.existsByEmail(employeeRequest.getEmail())).thenReturn(false);
        when(employeeMapper.toEntity(any(EmployeeRequestDTO.class))).thenReturn(employeeEntity);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employeeEntity);
        when(employeeMapper.toResponseDTO(any(Employee.class))).thenReturn(employeeResponse);

        // When
        ApiResponse<EmployeeResponseDTO> response = employeeService.createEmployee(employeeRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Employee Created Successfully");
        assertThat(response.getData().getName()).isEqualTo("John Doe");

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void testCreateEmployee_EmailAlreadyExists() {
        // Given
        when(employeeRepository.existsByEmail(employeeRequest.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(UserAlreadyExistsException.class, () -> {
            employeeService.createEmployee(employeeRequest);
        });

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void testGetEmployeeById_Success() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employeeEntity));
        when(employeeMapper.toResponseDTO(employeeEntity)).thenReturn(employeeResponse);

        // When
        ApiResponse<EmployeeResponseDTO> response = employeeService.getEmployeeById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getName()).isEqualTo("John Doe");
    }

    @Test
    void testGetEmployeeById_NotFound() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.getEmployeeById(1L);
        });
    }

    @Test
    void testDeleteEmployee_Success() {
        // Given
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employeeEntity));
        doNothing().when(employeeRepository).delete(employeeEntity);

        // When
        ApiResponse<String> response = employeeService.deleteEmployee(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Employee Deleted Successfully");

        verify(employeeRepository, times(1)).delete(employeeEntity);
    }
}
