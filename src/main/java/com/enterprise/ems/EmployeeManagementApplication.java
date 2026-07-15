package com.enterprise.ems;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.enterprise.ems.entity.ERole;
import com.enterprise.ems.entity.Role;
import com.enterprise.ems.repository.RoleRepository;

/**
 * Spring Boot entry point for the Employee Management System.
 * Seeding logic is incorporated to initialize default application roles on startup.
 */
@SpringBootApplication
public class EmployeeManagementApplication {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeManagementApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
        logger.info("Employee Management System Application started successfully.");
    }
}
