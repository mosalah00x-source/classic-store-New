package com.classicstore.audit;

import com.classicstore.identity.UserRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuditEventWriter {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final RequestMatcher adminRequestMatcher;

    public AuditEventWriter(JdbcTemplate jdbc, ObjectMapper mapper, RequestMatcher adminRequestMatcher) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.adminRequestMatcher = adminRequestMatcher;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void loginSuccess(UserRecord user, String remoteAddress, String correlationId) {
        insert(user.id(), user.role(), remoteAddress, "LOGIN_SUCCESS", "USER",
                user.id().toString(), correlationId, Map.of());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void loginFailure(String remoteAddress, String correlationId) {
        insert(null, null, remoteAddress, "LOGIN_FAILURE", null, null,
                correlationId, Map.of());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void rejectedAdminAccess(HttpServletRequest request) {
        if (!adminRequestMatcher.matches(request)) {
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID actorId = null;
        String actorRole = null;
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof String principal) {
            try {
                actorId = UUID.fromString(principal);
                actorRole = authentication.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .filter(a -> a.startsWith("ROLE_"))
                        .map(a -> a.substring(5))
                        .filter(role -> java.util.Set.of("ADMIN", "EDITOR", "CUSTOMER",
                                "OPERATIONS", "WAREHOUSE", "SUPPORT").contains(role))
                        .findFirst().orElse(null);
            } catch (IllegalArgumentException ignored) {
                actorId = null;
                actorRole = null;
            }
        }
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("path", request.getRequestURI());
        metadata.put("method", request.getMethod());
        Object trace = request.getAttribute("traceId");
        if (trace instanceof String value && !value.isBlank()) {
            metadata.put("correlation_id", value);
        }
        Object reason = request.getAttribute("identity.adminRejection");
        if (reason instanceof String value && !value.isBlank()) {
            metadata.put("reason", value);
        }
        insert(actorId, actorRole, null, "ADMIN_ACCESS_REJECTED", "HTTP_REQUEST",
                request.getRequestURI(), trace == null ? null : trace.toString(), metadata);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void categoryMutation(UUID actorId, String actorRole, String action,
                                 UUID categoryId, String correlationId,
                                 Map<String, Object> beforeData,
                                 Map<String, Object> afterData) {
        try {
            jdbc.update("""
                    INSERT INTO store.audit_events
                        (actor_user_id, actor_role, action, entity_type, entity_id,
                         correlation_id, before_data, after_data, metadata)
                    VALUES (?, CAST(? AS store.user_role), ?, 'CATEGORY', ?, ?,
                            CAST(? AS jsonb), CAST(? AS jsonb), '{}'::jsonb)
                    """,
                    actorId, actorRole, action, categoryId.toString(), correlationId,
                    beforeData == null ? null : mapper.writeValueAsString(beforeData),
                    afterData == null ? null : mapper.writeValueAsString(afterData));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize allowlisted category audit data", e);
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void bootstrapSuccess(UserRecord user) {
        insert(user.id(), user.role(), null, "ADMIN_BOOTSTRAP_SUCCESS", "USER",
                user.id().toString(), null, Map.of());
    }

    private void insert(UUID actorId, String role, String ip, String action,
                        String entityType, String entityId, String correlationId,
                        Map<String, Object> metadata) {
        try {
            jdbc.update("""
                    INSERT INTO store.audit_events
                        (actor_user_id, actor_role, actor_ip, action, entity_type,
                         entity_id, correlation_id, metadata)
                    VALUES (?, CAST(? AS store.user_role), CAST(? AS inet), ?,
                            ?, ?, ?, CAST(? AS jsonb))
                    """,
                    actorId, role, ip, action, entityType, entityId, correlationId,
                    mapper.writeValueAsString(metadata));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize allowlisted audit metadata", e);
        }
    }
}
