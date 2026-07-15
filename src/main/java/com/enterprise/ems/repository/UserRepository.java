package com.enterprise.ems.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.enterprise.ems.entity.User;

import java.util.Optional;

/**
 * Repository interface for User entity database operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their username.
     *
     * @param username The username search parameter
     * @return An Optional containing the User if found, or empty.
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if a User exists with the given username.
     * Used for registration validation.
     *
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    Boolean existsByUsername(String username);

    /**
     * Check if a User exists with the given email.
     * Used for registration validation.
     *
     * @param email The email to check
     * @return true if email exists, false otherwise
     */
    Boolean existsByEmail(String email);
}
