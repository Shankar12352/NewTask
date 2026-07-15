package com.enterprise.ems.entity;

/**
 * Enum representing application user roles.
 * Spring Security requires roles to be prefixed with 'ROLE_' for standard evaluation.
 */
public enum ERole {
    ROLE_USER,
    ROLE_ADMIN
}
