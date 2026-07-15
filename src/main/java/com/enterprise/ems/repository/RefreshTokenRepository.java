package com.enterprise.ems.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import com.enterprise.ems.entity.RefreshToken;
import com.enterprise.ems.entity.User;

import java.util.Optional;

/**
 * Repository interface for RefreshToken database operations.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Finds a RefreshToken entity by its unique token value.
     *
     * @param token The token string to search
     * @return An Optional containing the RefreshToken if found, or empty.
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Deletes all refresh tokens linked to a specific user.
     * Annotated with @Modifying to support database mutation inside custom queries.
     *
     * @param user The User owner
     * @return Number of deleted tokens
     */
    @Modifying
    int deleteByUser(User user);
}
