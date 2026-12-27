package com.classicstore.admin;

import com.classicstore.identity.TokenService;
import com.classicstore.identity.PasswordResetTokenService;
import com.classicstore.identity.UserRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.net.URI;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(AdminSecurityProbeController.class)
class AdminSecurityIntegrationTest {
    private static final String PROBE = "/api/v1/admin/__test/security-probe";
    private static final String PASSWORD = "StrongPassword#2026";
    private static final String JWT_SECRET =
            "dGVzdC1qd3Qtc2VjcmV0LWZvci1jbGFzc2ljLXN0b3JlLWF0LWxlYXN0LTMyLWJ5dGVzIQ==";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired TokenService tokens;
    @Autowired PasswordResetTokenService resetTokens;
    @Autowired PasswordEncoder passwords;
    @Autowired ObjectMapper json;

    private UserRecord createUser(String role, boolean active, boolean mustChange,
                                  long tokenVersion, String password) {
        UUID id = UUID.randomUUID();
        String email = "adm2-" + id + "@example.test";
        String passwordHash = passwords.encode(password);
        jdbc.update("""
                INSERT INTO store.users
                    (id, email, password_hash, first_name, last_name, role,
                     is_active, must_change_password, token_version)
                VALUES (?, ?, ?, 'Admin', 'Test', ?::store.user_role, ?, ?, ?)
                """, id, email, passwordHash, role, active, mustChange, tokenVersion);
        return new UserRecord(id, email, null, passwordHash,
                "Admin", "Test", role, active, mustChange, tokenVersion);
    }

    private String token(UserRecord user, String type) {
        return tokens.issue(user, type);
    }

    @Test
    void anonymousAdminRequestReturns401() throws Exception {
        mvc.perform(get(PROBE)).andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotEnterAdminBoundary() throws Exception {
        UserRecord customer = createUser("CUSTOMER", true, false, 0, PASSWORD);
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(customer, "access")))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='ADMIN_ACCESS_REJECTED' AND actor_user_id=?
                  AND actor_ip IS NULL
                """, Integer.class, customer.id())).isEqualTo(1);
    }

    @Test
    void disabledAdminIsRejectedEvenWhenJwtIsUnexpired() throws Exception {
        UserRecord admin = createUser("ADMIN", false, false, 0, PASSWORD);
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(admin, "access")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void revokedAdminRoleIsRejectedWith403() throws Exception {
        UserRecord admin = createUser("ADMIN", true, false, 0, PASSWORD);
        String refresh = token(admin, "refresh");
        jdbc.update("UPDATE store.users SET role='CUSTOMER' WHERE id=?", admin.id());
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(admin, "access")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/refresh").header("Authorization", "Bearer " + refresh))
                .andExpect(status().isForbidden());
    }

    @Test
    void forcedPasswordChangeBlocksAdminOperationsAndRefresh() throws Exception {
        UserRecord admin = createUser("ADMIN", true, true, 0, PASSWORD);
        assertThat(tokens.parse(token(admin, "access")).get("token_version", Number.class).longValue()).isZero();
        assertThat(tokens.parse(token(admin, "refresh")).get("token_version", Number.class).longValue()).isZero();
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(admin, "access")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/refresh")
                        .header("Authorization", "Bearer " + token(admin, "refresh")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/actuator/health")
                        .header("Authorization", "Bearer " + token(admin, "access")))
                .andExpect(status().isForbidden());
    }

    @Test
    void encodedAdminPathCannotBypassForcedPasswordChange() throws Exception {
        UserRecord admin = createUser("ADMIN", true, true, 0, PASSWORD);
        URI encodedAdminPath = URI.create("/api/v1/%61dmin/__test/security-probe");

        mvc.perform(get(encodedAdminPath)
                        .header("Authorization", "Bearer " + token(admin, "access")))
                .andExpect(status().isForbidden());

        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='ADMIN_ACCESS_REJECTED'
                  AND actor_user_id=?
                  AND metadata->>'path'=?
                """, Integer.class, admin.id(), encodedAdminPath.getRawPath())).isEqualTo(1);
    }

    @Test
    void warehouseForbiddenFromCustomerRouteDoesNotAuditAdminRejection() throws Exception {
        UserRecord warehouse = createUser("WAREHOUSE", true, false, 0, PASSWORD);

        mvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + token(warehouse, "access")))
                .andExpect(status().isForbidden());

        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='ADMIN_ACCESS_REJECTED' AND actor_user_id=?
                """, Integer.class, warehouse.id())).isZero();
    }

    @Test
    void adminTokenWithoutTokenVersionIsRejected() throws Exception {
        UserRecord admin = createUser("ADMIN", true, false, 0, PASSWORD);
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(JWT_SECRET));
        String missingVersion = Jwts.builder()
                .claims(Map.of("role", "ADMIN", "typ", "access"))
                .subject(admin.id().toString())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(900)))
                .signWith(key)
                .compact();
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + missingVersion))
                .andExpect(status().isUnauthorized());
        String missingVersionRefresh = Jwts.builder()
                .claims(Map.of("role", "ADMIN", "typ", "refresh"))
                .subject(admin.id().toString())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(604800)))
                .signWith(key)
                .compact();
        mvc.perform(post("/api/v1/auth/refresh")
                        .header("Authorization", "Bearer " + missingVersionRefresh))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/password/change")
                        .header("Authorization", "Bearer " + missingVersion)
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "currentPassword", PASSWORD,
                                "newPassword", "AnotherStrong#2026"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void disabledAdminRefreshIsRejected() throws Exception {
        UserRecord admin = createUser("ADMIN", false, false, 0, PASSWORD);
        mvc.perform(post("/api/v1/auth/refresh")
                        .header("Authorization", "Bearer " + token(admin, "refresh")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void editorWithCurrentTokenVersionPassesOuterAdminBoundary() throws Exception {
        UserRecord editor = createUser("EDITOR", true, false, 4, PASSWORD);
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(editor, "access")))
                .andExpect(status().isOk());
    }

    @Test
    void passwordResetClearsForcedStateAndInvalidatesOldAdminTokens() throws Exception {
        UserRecord admin = createUser("ADMIN", true, true, 0, PASSWORD);
        String oldAccess = token(admin, "access");
        String oldRefresh = token(admin, "refresh");
        String resetToken = resetTokens.issue(admin);

        mvc.perform(post("/api/v1/auth/password/reset")
                        .header("Authorization", "Bearer " + resetToken)
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("newPassword", "ResetAdminPassword#2026"))))
                .andExpect(status().isOk());

        Map<String, Object> state = jdbc.queryForMap(
                "SELECT must_change_password, token_version FROM store.users WHERE id=?", admin.id());
        assertThat(state.get("must_change_password")).isEqualTo(false);
        assertThat(((Number) state.get("token_version")).longValue()).isEqualTo(1L);
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + oldAccess))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/refresh").header("Authorization", "Bearer " + oldRefresh))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginAuditStoresNoUnknownIdentifier() throws Exception {
        String email = "audit-login-" + UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/v1/auth/register").contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "email", email, "password", PASSWORD,
                                "firstName", "Audit", "lastName", "Test"))))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON)
                        .header("X-Forwarded-For", "203.0.113.77")
                        .with(request -> { request.setRemoteAddr("192.0.2.44"); return request; })
                        .content(json.writeValueAsString(Map.of("identifier", email, "password", PASSWORD))))
                .andExpect(status().isOk());

        String unknown = "not-present-" + UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON)
                        .with(request -> { request.setRemoteAddr("192.0.2.45"); return request; })
                        .content(json.writeValueAsString(Map.of("identifier", unknown, "password", PASSWORD))))
                .andExpect(status().isUnauthorized());

        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='LOGIN_SUCCESS' AND actor_user_id IS NOT NULL
                """, Integer.class)).isGreaterThan(0);
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='LOGIN_SUCCESS' AND actor_user_id IS NOT NULL
                  AND host(actor_ip)='192.0.2.44'
                """, Integer.class)).isGreaterThan(0);
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE metadata::text LIKE '%StrongPassword#2026%'
                   OR metadata::text LIKE '%accessToken%'
                   OR metadata::text LIKE '%refreshToken%'
                """, Integer.class)).isZero();
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                WHERE action='LOGIN_FAILURE' AND actor_user_id IS NULL
                  AND host(actor_ip)='192.0.2.45' AND metadata::text NOT LIKE ?
                """, Integer.class, "%" + unknown + "%")).isGreaterThan(0);
    }

    @Test
    void customerPasswordChangeReuseBehaviorRemainsUnchanged() throws Exception {
        UserRecord customer = createUser("CUSTOMER", true, false, 0, PASSWORD);
        mvc.perform(post("/api/v1/auth/password/change")
                        .header("Authorization", "Bearer " + token(customer, "access"))
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "currentPassword", PASSWORD, "newPassword", PASSWORD))))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT token_version FROM store.users WHERE id=?",
                Long.class, customer.id())).isZero();
    }

    @Test
    void adminPasswordChangeRejectsReusingCurrentPassword() throws Exception {
        UserRecord admin = createUser("ADMIN", true, false, 0, PASSWORD);
        mvc.perform(post("/api/v1/auth/password/change")
                        .header("Authorization", "Bearer " + token(admin, "access"))
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "currentPassword", PASSWORD, "newPassword", PASSWORD))))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT token_version FROM store.users WHERE id=?",
                Long.class, admin.id())).isZero();
        assertThat(passwords.matches(PASSWORD, jdbc.queryForObject(
                "SELECT password_hash FROM store.users WHERE id=?", String.class, admin.id()))).isTrue();
    }

    @Test
    void adminPasswordResetRejectsReusingCurrentPassword() throws Exception {
        UserRecord admin = createUser("ADMIN", true, false, 0, PASSWORD);
        String resetToken = resetTokens.issue(admin);
        mvc.perform(post("/api/v1/auth/password/reset")
                        .header("Authorization", "Bearer " + resetToken)
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("newPassword", PASSWORD))))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT token_version FROM store.users WHERE id=?",
                Long.class, admin.id())).isZero();
        assertThat(passwords.matches(PASSWORD, jdbc.queryForObject(
                "SELECT password_hash FROM store.users WHERE id=?", String.class, admin.id()))).isTrue();
    }

    @Test
    void loginAndRejectedAccessRemainAvailableWhenAuditInsertFails() throws Exception {
        UserRecord customer = createUser("CUSTOMER", true, false, 0, PASSWORD);
        jdbc.execute("""
                CREATE OR REPLACE FUNCTION store.reject_test_audit_insert()
                RETURNS trigger LANGUAGE plpgsql AS 'BEGIN RAISE EXCEPTION ''test audit insert failure''; END;';
                """);
        jdbc.execute("""
                CREATE TRIGGER trg_test_reject_audit_insert
                BEFORE INSERT ON store.audit_events
                FOR EACH ROW EXECUTE FUNCTION store.reject_test_audit_insert()
                """);
        try {
            mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of(
                                    "identifier", customer.email(), "password", PASSWORD))))
                    .andExpect(status().isOk());
            mvc.perform(get(PROBE).header("Authorization", "Bearer " + token(customer, "access")))
                    .andExpect(status().isForbidden());
        } finally {
            jdbc.execute("DROP TRIGGER trg_test_reject_audit_insert ON store.audit_events");
            jdbc.execute("DROP FUNCTION store.reject_test_audit_insert()");
        }
    }

    @Test
    void passwordChangeClearsForcedStateAndInvalidatesOldAdminTokens() throws Exception {
        UserRecord admin = createUser("ADMIN", true, true, 0, PASSWORD);
        String oldAccess = token(admin, "access");
        String oldRefresh = token(admin, "refresh");

        mvc.perform(post("/api/v1/auth/password/change")
                        .header("Authorization", "Bearer " + oldAccess)
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "currentPassword", PASSWORD,
                                "newPassword", "AnotherStrong#2026"))))
                .andExpect(status().isOk());

        Map<String, Object> state = jdbc.queryForMap(
                "SELECT must_change_password, token_version FROM store.users WHERE id=?", admin.id());
        assertThat(state.get("must_change_password")).isEqualTo(false);
        assertThat(((Number) state.get("token_version")).longValue()).isEqualTo(1L);

        mvc.perform(get(PROBE).header("Authorization", "Bearer " + oldAccess))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/refresh").header("Authorization", "Bearer " + oldRefresh))
                .andExpect(status().isUnauthorized());

        String login = mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "identifier", admin.email(),
                                "password", "AnotherStrong#2026"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode pair = json.readTree(login);
        mvc.perform(get(PROBE).header("Authorization", "Bearer " + pair.get("accessToken").asText()))
                .andExpect(status().isOk());
    }
}
