package com.enterprise.ems.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.enterprise.ems.entity.ERole;
import com.enterprise.ems.entity.Role;

import java.util.Optional;

/**
 * Repository interface for Role entity database operations.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    
    /**
     * Find a Role entity by its enum name.
     *
     * @param name The ERole enum name (e.g. ROLE_USER, ROLE_ADMIN)
     * @return An Optional containing the Role if found, or empty.
     */
    Optional<Role> findByName(ERole name);
}
