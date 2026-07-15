package com.enterprise.ems.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.enterprise.ems.dto.ApiResponse;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;
import com.enterprise.ems.entity.Employee;
import com.enterprise.ems.exception.EmployeeNotFoundException;
import com.enterprise.ems.exception.UserAlreadyExistsException;
import com.enterprise.ems.mapper.EmployeeMapper;
import com.enterprise.ems.repository.EmployeeRepository;
import com.enterprise.ems.service.EmployeeService;

/**
 * Service implementation containing CRUD operations, search methods,
 * and dynamic filtering logic for Employee entities.
 */
@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    // Constructor Injection (Safe, explicit, follows SOLID principles)
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    @Transactional
    public ApiResponse<EmployeeResponseDTO> createEmployee(EmployeeRequestDTO requestDTO) {
        logger.debug("Attempting to create employee with email: {}", requestDTO.getEmail());

        if (employeeRepository.existsByEmail(requestDTO.getEmail())) {
            logger.warn("Create employee failed: Email '{}' already exists", requestDTO.getEmail());
            throw new UserAlreadyExistsException("Employee with email '" + requestDTO.getEmail() + "' already exists!");
        }

        Employee employee = employeeMapper.toEntity(requestDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Successfully created employee with ID: {}", savedEmployee.getId());

        return ApiResponse.success("Employee Created Successfully", employeeMapper.toResponseDTO(savedEmployee));
    }

    @Override
    @Transactional
    public ApiResponse<EmployeeResponseDTO> updateEmployee(Long id, EmployeeRequestDTO requestDTO) {
        logger.debug("Attempting to update employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Update employee failed: Employee with ID '{}' not found", id);
                    return new EmployeeNotFoundException("Employee Not Found with ID: " + id);
                });

        // If email is changing, make sure it is not already taken by another record
        if (!employee.getEmail().equalsIgnoreCase(requestDTO.getEmail()) &&
                employeeRepository.existsByEmail(requestDTO.getEmail())) {
            logger.warn("Update employee failed: Email '{}' already taken by another record", requestDTO.getEmail());
            throw new UserAlreadyExistsException("Employee email '" + requestDTO.getEmail() + "' already taken by another employee record!");
        }

        employeeMapper.updateEntity(requestDTO, employee);
        Employee updatedEmployee = employeeRepository.save(employee);
        logger.info("Successfully updated employee with ID: {}", updatedEmployee.getId());

        return ApiResponse.success("Employee Updated Successfully", employeeMapper.toResponseDTO(updatedEmployee));
    }

    @Override
    @Transactional
    public ApiResponse<String> deleteEmployee(Long id) {
        logger.debug("Attempting to delete employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Delete employee failed: Employee with ID '{}' not found", id);
                    return new EmployeeNotFoundException("Employee Not Found with ID: " + id);
                });

        employeeRepository.delete(employee);
        logger.info("Successfully deleted employee with ID: {}", id);

        return ApiResponse.success("Employee Deleted Successfully");
    }

    @Override
    public ApiResponse<EmployeeResponseDTO> getEmployeeById(Long id) {
        logger.debug("Fetching employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Get employee failed: Employee with ID '{}' not found", id);
                    return new EmployeeNotFoundException("Employee Not Found with ID: " + id);
                });

        return ApiResponse.success("Employee Retrieved Successfully", employeeMapper.toResponseDTO(employee));
    }

    @Override
    public ApiResponse<Page<EmployeeResponseDTO>> getEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department,
            String position) {
        
        logger.debug("Fetching pageable employees list: page={}, size={}, sortBy={}, direction={}", page, size, sortBy, direction);

        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        // Dynamic Query Building using JPA Specification
        Specification<Employee> spec = Specification.where(null);

        if (department != null && !department.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("department"), department));
        }

        if (position != null && !position.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("position"), position));
        }

        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);
        Page<EmployeeResponseDTO> dtoPage = employeePage.map(employeeMapper::toResponseDTO);

        return ApiResponse.success("Employees Retrieved Successfully", dtoPage);
    }

    @Override
    public ApiResponse<Page<EmployeeResponseDTO>> searchEmployees(
            String query,
            int page,
            int size,
            String sortBy,
            String direction) {

        logger.debug("Searching employees matching '{}': page={}, size={}, sortBy={}", query, page, size, sortBy);

        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employeePage = employeeRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrPositionContainingIgnoreCase(
                        query, query, query, query, pageable
                );

        Page<EmployeeResponseDTO> dtoPage = employeePage.map(employeeMapper::toResponseDTO);

        return ApiResponse.success("Search completed successfully", dtoPage);
    }
}
