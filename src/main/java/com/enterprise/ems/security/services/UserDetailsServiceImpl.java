package com.enterprise.ems.security.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.enterprise.ems.entity.User;
import com.enterprise.ems.repository.UserRepository;

/**
 * Service that implements the UserDetailsService interface.
 * Retrieves User records from the database and constructs UserDetailsImpl.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    // Constructor Injection (Safe, clear, and follows SOLID principles)
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads a user by their username from the database.
     * Uses transactional context to ensure roles are loaded correctly.
     *
     * @param username The identifier username
     * @return UserDetailsImpl representing the user
     * @throws UsernameNotFoundException if the username is not found in database
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return UserDetailsImpl.build(user);
    }
}
