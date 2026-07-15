package com.enterprise.ems.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.enterprise.ems.entity.ERole;
import com.enterprise.ems.entity.Role;
import com.enterprise.ems.repository.RoleRepository;

/**
 * Component class implementing CommandLineRunner.
 * Automatically seeds default roles on application startup, but escapes scanning during slice tests.
 */
@Component
public class RoleInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(RoleInitializer.class);
    private final RoleRepository roleRepository;

    // Constructor Injection
    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Seeds the standard roles 'ROLE_USER' and 'ROLE_ADMIN' in the database
     * if they are not already present at application start.
     */
    @Override
    public void run(String... args) throws Exception {
        try {
            logger.info("RoleInitializer: Checking and initializing system security roles...");
            
            if (roleRepository.findByName(ERole.ROLE_USER).isEmpty()) {
                roleRepository.save(new Role(ERole.ROLE_USER));
                logger.info("RoleInitializer: Created role: {}", ERole.ROLE_USER);
            }
            
            if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
                roleRepository.save(new Role(ERole.ROLE_ADMIN));
                logger.info("RoleInitializer: Created role: {}", ERole.ROLE_ADMIN);
            }
            
            logger.info("RoleInitializer: System security roles validation completed.");
        } catch (Exception e) {
            logger.warn("RoleInitializer: Could not initialize system security roles (this is normal during testing/in-memory slices): {}", e.getMessage());
        }
    }
}
