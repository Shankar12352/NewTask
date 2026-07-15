package com.enterprise.ems.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.enterprise.ems.dto.*;
import com.enterprise.ems.entity.*;
import com.enterprise.ems.exception.*;
import com.enterprise.ems.repository.*;
import com.enterprise.ems.security.jwt.JwtUtils;
import com.enterprise.ems.security.services.UserDetailsImpl;
import com.enterprise.ems.service.AuthService;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service implementation containing authentication, registration,
 * and token refresh session lifecycle management.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    @Value("${ems.app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    // Constructor Injection (Safe, explicit, follows SOLID principles)
    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder encoder,
            JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    @Transactional
    public ApiResponse<JwtResponse> authenticateUser(LoginRequest loginRequest) {
        logger.debug("Attempting authentication for user '{}'", loginRequest.getUsername());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

            String jwt = jwtUtils.generateJwtToken(authentication);

            List<String> roles = userPrincipal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            // Cycle/Create new refresh token for this user
            RefreshToken refreshToken = createRefreshToken(userPrincipal.getId());

            logger.info("User '{}' successfully authenticated", userPrincipal.getUsername());

            return ApiResponse.success("Login Successful", new JwtResponse(
                    jwt,
                    refreshToken.getToken(),
                    userPrincipal.getId(),
                    userPrincipal.getUsername(),
                    userPrincipal.getEmail(),
                    roles
            ));
        } catch (Exception e) {
            logger.error("Authentication failed for user '{}': {}", loginRequest.getUsername(), e.getMessage());
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    @Override
    @Transactional
    public ApiResponse<String> registerUser(RegisterRequest registerRequest) {
        logger.debug("Processing registration request for username '{}'", registerRequest.getUsername());

        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new UserAlreadyExistsException("Error: Username is already taken!");
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new UserAlreadyExistsException("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                encoder.encode(registerRequest.getPassword())
        );

        Set<String> strRoles = registerRequest.getRoles();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Default User Role is not initialized."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role.toLowerCase()) {
                    case "admin" -> {
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Admin Role is not initialized."));
                        roles.add(adminRole);
                    }
                    default -> {
                        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: User Role is not initialized."));
                        roles.add(userRole);
                    }
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);

        logger.info("User '{}' successfully registered", registerRequest.getUsername());
        return ApiResponse.success("User registered successfully!");
    }

    @Override
    @Transactional
    public ApiResponse<JwtResponse> refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();
        logger.debug("Received token refresh request for token: {}", requestRefreshToken);

        return refreshTokenRepository.findByToken(requestRefreshToken)
                .map(this::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtUtils.generateTokenFromUsername(user.getUsername());
                    
                    List<String> roles = user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.toList());

                    logger.info("Successfully refreshed JWT for user '{}'", user.getUsername());
                    return ApiResponse.success("Token Refreshed Successfully", new JwtResponse(
                            token,
                            requestRefreshToken,
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            roles
                    ));
                })
                .orElseThrow(() -> new JwtAuthenticationException(requestRefreshToken, "Refresh token is not in database!"));
    }

    @Override
    @Transactional
    public ApiResponse<String> logoutUser(Long userId) {
        logger.debug("Processing logout request for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EmployeeNotFoundException("User not found with ID: " + userId));

        refreshTokenRepository.deleteByUser(user);
        logger.info("User ID '{}' successfully logged out and session cleared", userId);
        return ApiResponse.success("User logged out successfully");
    }

    /**
     * Create or rotate the RefreshToken session for a user.
     */
    private RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId).get();
        
        // Remove existing token to maintain 1-to-1 integrity
        refreshTokenRepository.deleteByUser(user);
        refreshTokenRepository.flush();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(UUID.randomUUID().toString());

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Validates if the refresh token expiration is still valid.
     */
    private RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            logger.warn("Refresh token was expired for user '{}' and has been removed from database", token.getUser().getUsername());
            throw new JwtAuthenticationException(token.getToken(), "Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
}
