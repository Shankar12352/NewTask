package com.enterprise.ems.mapper;

import org.springframework.stereotype.Component;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;
import com.enterprise.ems.entity.Employee;

/**
 * Mapper utility class to convert between Employee JPA entities
 * and their corresponding DTO representations.
 * Employs clean, manually constructed builder mapping.
 */
@Component
public class EmployeeMapper {

    /**
     * Map Employee entity to EmployeeResponseDTO.
     *
     * @param employee The Employee entity
     * @return EmployeeResponseDTO instance
     */
    public EmployeeResponseDTO toResponseDTO(Employee employee) {
        if (employee == null) {
            return null;
        }

        return EmployeeResponseDTO.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .salary(employee.getSalary())
                .dateOfJoining(employee.getDateOfJoining())
                .build();
    }

    /**
     * Map EmployeeRequestDTO to new Employee entity.
     *
     * @param requestDTO EmployeeRequestDTO input
     * @return Employee entity instance
     */
    public Employee toEntity(EmployeeRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }

        return Employee.builder()
                .name(requestDTO.getName())
                .email(requestDTO.getEmail())
                .department(requestDTO.getDepartment())
                .position(requestDTO.getPosition())
                .salary(requestDTO.getSalary())
                .dateOfJoining(requestDTO.getDateOfJoining())
                .build();
    }

    /**
     * Update an existing Employee entity with new values from EmployeeRequestDTO.
     *
     * @param requestDTO New values DTO
     * @param employee   Existing Entity to update
     */
    public void updateEntity(EmployeeRequestDTO requestDTO, Employee employee) {
        if (requestDTO == null || employee == null) {
            return;
        }

        employee.setName(requestDTO.getName());
        employee.setEmail(requestDTO.getEmail());
        employee.setDepartment(requestDTO.getDepartment());
        employee.setPosition(requestDTO.getPosition());
        employee.setSalary(requestDTO.getSalary());
        employee.setDateOfJoining(requestDTO.getDateOfJoining());
    }
}
