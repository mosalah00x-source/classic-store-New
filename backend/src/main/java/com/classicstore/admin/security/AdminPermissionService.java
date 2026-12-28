package com.classicstore.admin.security;

import com.classicstore.audit.AuditEventWriter;
import com.classicstore.common.error.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class AdminPermissionService {
    private static final Logger log = LoggerFactory.getLogger(AdminPermissionService.class);
    private final JdbcTemplate jdbc;
    private final AuditEventWriter audit;

    public AdminPermissionService(JdbcTemplate jdbc, AuditEventWriter audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    public Actor requirePermission(String permissionCode, HttpServletRequest request) {
        UUID actorId = authenticatedActorId();
        if (actorId != null) {
            var roles = jdbc.query("""
                    SELECT u.role::text
                      FROM store.users u
                      JOIN store.role_permissions rp ON rp.role = u.role
                      JOIN store.permissions p ON p.permission_code = rp.permission_code
                     WHERE u.id = ? AND u.is_active = true
                       AND u.must_change_password = false AND p.permission_code = ?
                    """, (rs, row) -> rs.getString(1), actorId, permissionCode);
            if (!roles.isEmpty()) return new Actor(actorId, roles.getFirst());
        }
        reject(request, "MISSING_PERMISSION");
        throw forbidden();
    }

    public Actor requireAdmin(HttpServletRequest request) {
        UUID actorId = authenticatedActorId();
        if (actorId != null) {
            var roles = jdbc.query("""
                    SELECT role::text FROM store.users
                     WHERE id = ? AND is_active = true AND must_change_password = false
                    """, (rs, row) -> rs.getString(1), actorId);
            if (!roles.isEmpty() && "ADMIN".equals(roles.getFirst())) return new Actor(actorId, "ADMIN");
        }
        reject(request, "ADMIN_ROLE_REQUIRED");
        throw forbidden();
    }

    private UUID authenticatedActorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof String principal)) return null;
        try { return UUID.fromString(principal); }
        catch (IllegalArgumentException ex) { return null; }
    }

    private void reject(HttpServletRequest request, String reason) {
        if (request == null) return;
        request.setAttribute("identity.adminRejection", reason);
        try { audit.rejectedAdminAccess(request); }
        catch (Exception ex) { log.warn("Audit write failed for service-level administrative rejection"); }
    }

    private static BusinessException forbidden() {
        return new BusinessException("FORBIDDEN", "ليس لديك صلاحية لهذا الإجراء",
                "You do not have permission", HttpStatus.FORBIDDEN, Map.of());
    }

    public record Actor(UUID id, String role) {}
}
