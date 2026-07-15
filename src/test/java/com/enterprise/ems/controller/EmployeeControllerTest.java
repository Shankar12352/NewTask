package com.enterprise.ems.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import com.enterprise.ems.config.WebSecurityConfig;
import com.enterprise.ems.dto.ApiResponse;
import com.enterprise.ems.dto.EmployeeRequestDTO;
import com.enterprise.ems.dto.EmployeeResponseDTO;
import com.enterprise.ems.security.jwt.AuthEntryPointJwt;
import com.enterprise.ems.security.jwt.JwtUtils;
import com.enterprise.ems.security.services.UserDetailsServiceImpl;
import com.enterprise.ems.service.EmployeeService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMVC-based Web Slice tests for the EmployeeController.
 * Verifies API routing, payload serialization, and role-based endpoint security.
 */
@WebMvcTest(EmployeeController.class)
@Import({WebSecurityConfig.class, AuthEntryPointJwt.class})
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    private EmployeeRequestDTO employeeRequest;
    private EmployeeResponseDTO employeeResponse;

    @BeforeEach
    void setUp() {
        employeeRequest = EmployeeRequestDTO.builder()
                .name("Bob Vance")
                .email("bob.vance@enterprise.com")
                .department("Refrigeration")
                .position("Manager")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2022, 3, 20))
                .build();

        employeeResponse = EmployeeResponseDTO.builder()
                .id(2L)
                .name("Bob Vance")
                .email("bob.vance@enterprise.com")
                .department("Refrigeration")
                .position("Manager")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2022, 3, 20))
                .build();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testCreateEmployee_AsAdmin_Success() throws Exception {
        // Given
        when(employeeService.createEmployee(any(EmployeeRequestDTO.class)))
                .thenReturn(ApiResponse.success("Employee Created Successfully", employeeResponse));

        // When & Then
        mockMvc.perform(post("/api/employees")
                        .with(csrf()) // Standard CSRF token post-processing for Spring Security
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Employee Created Successfully"))
                .andExpect(jsonPath("$.data.name").value("Bob Vance"));
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void testCreateEmployee_AsUser_Forbidden() throws Exception {
        // When & Then (Users are forbidden from calling POST /api/employees)
        mockMvc.perform(post("/api/employees")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void testGetEmployeeById_AsUser_Success() throws Exception {
        // Given
        when(employeeService.getEmployeeById(2L))
                .thenReturn(ApiResponse.success("Employee Retrieved Successfully", employeeResponse));

        // When & Then
        mockMvc.perform(get("/api/employees/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Bob Vance"));
    }

    @Test
    void testGetEmployeeById_Anonymous_Unauthorized() throws Exception {
        // When & Then (Anonymous users without tokens are blocked)
        mockMvc.perform(get("/api/employees/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
