package com.classicstore.admin.bootstrap;

import com.classicstore.audit.AuditEventWriter;
import com.classicstore.identity.UserRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminBootstrapService {
    private static final long BOOTSTRAP_LOCK_KEY = 7_104_202_612L;

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwords;
    private final AuditEventWriter audit;

    public AdminBootstrapService(JdbcTemplate jdbc, PasswordEncoder passwords,
                                 AuditEventWriter audit) {
        this.jdbc = jdbc;
        this.passwords = passwords;
        this.audit = audit;
    }

    @Transactional
    public UserRecord bootstrap(String email, String initialPassword) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("An ADMIN email address is required");
        }
        if (initialPassword == null || initialPassword.isBlank() || initialPassword.length() < 10 || initialPassword.length() > 72) {
            throw new IllegalArgumentException("The initial ADMIN password must be 10 to 72 characters long");
        }

        jdbc.query("select pg_advisory_xact_lock(?)",
                (org.springframework.jdbc.core.ResultSetExtractor<Void>) rs -> null,
                BOOTSTRAP_LOCK_KEY);

        Integer existing = jdbc.queryForObject(
                "select count(*) from store.users where role='ADMIN'", Integer.class);
        if (existing != null && existing > 0) {
            throw new IllegalStateException("An ADMIN account already exists; bootstrap is closed");
        }

        UserRecord admin = jdbc.queryForObject("""
                INSERT INTO store.users
                    (email, password_hash, first_name, last_name, role,
                     is_active, must_change_password, token_version)
                VALUES (?, ?, 'Store', 'Administrator', 'ADMIN',
                        true, true, 0)
                RETURNING id, email, phone, password_hash, first_name, last_name,
                          role, is_active, must_change_password, token_version
                """, (rs, row) -> new UserRecord(
                rs.getObject("id", java.util.UUID.class),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("password_hash"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("role"),
                rs.getBoolean("is_active"),
                rs.getBoolean("must_change_password"),
                rs.getLong("token_version")
        ), email.trim().toLowerCase(java.util.Locale.ROOT), passwords.encode(initialPassword));

        audit.bootstrapSuccess(admin);
        return admin;
    }
}
