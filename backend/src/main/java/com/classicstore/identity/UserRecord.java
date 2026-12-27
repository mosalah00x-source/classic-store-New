package com.classicstore.identity;

import java.util.UUID;

public record UserRecord(
        UUID id,
        String email,
        String phone,
        String passwordHash,
        String firstName,
        String lastName,
        String role,
        boolean active,
        boolean mustChangePassword,
        long tokenVersion
) {
    public UserRecord(UUID id, String email, String phone, String passwordHash,
                      String firstName, String lastName, String role, boolean active) {
        this(id, email, phone, passwordHash, firstName, lastName, role, active, false, 0L);
    }
}
