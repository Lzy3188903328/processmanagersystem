package com.ghql.process_manager.common;

public enum Role {
    BOSS,
    MANAGER,
    EMPLOYEE;

    public static Role fromString(String role) {
        if (role == null) return EMPLOYEE;
        try {
            return valueOf(role);
        } catch (IllegalArgumentException e) {
            return EMPLOYEE;
        }
    }
}
