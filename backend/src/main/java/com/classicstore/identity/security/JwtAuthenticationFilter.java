package com.classicstore.identity.security;

import com.classicstore.identity.IdentityRepository;
import com.classicstore.identity.TokenService;
import com.classicstore.identity.UserRecord;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokens;
    private final IdentityRepository users;

    public JwtAuthenticationFilter(TokenService tokens, IdentityRepository users) {
        this.tokens = tokens;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null) {
            try {
                if (!header.startsWith("Bearer ")) throw new IllegalArgumentException();
                Claims claims = tokens.parse(header.substring(7));
                if (!"access".equals(claims.get("typ", String.class))) {
                    throw new IllegalArgumentException();
                }

                String tokenRole = claims.get("role", String.class);
                boolean adminToken = "ADMIN".equals(tokenRole) || "EDITOR".equals(tokenRole);
                boolean adminPath = req.getRequestURI().equals("/api/v1/admin")
                        || req.getRequestURI().startsWith("/api/v1/admin/");

                if (adminToken || adminPath) {
                    UUID userId = tokens.subject(claims);
                    UserRecord user = users.byId(userId).orElse(null);
                    if (user == null || !user.active()) {
                        rejectAsInvalid(req);
                    } else if (adminToken) {
                        Object version = claims.get("token_version");
                        if (!(version instanceof Number number)
                                || number.longValue() != user.tokenVersion()) {
                            rejectAsInvalid(req);
                        } else if (!user.role().equals(tokenRole)) {
                            req.setAttribute("identity.adminRejection", "ROLE_CHANGED");
                            setAuthentication(claims.getSubject(), "ADMIN_BLOCKED");
                        } else if (user.mustChangePassword()
                                && !("POST".equals(req.getMethod())
                                && "/api/v1/auth/password/change".equals(req.getRequestURI()))) {
                            req.setAttribute("identity.adminRejection", "MUST_CHANGE_PASSWORD");
                            setAuthentication(claims.getSubject(), "ADMIN_BLOCKED");
                        } else {
                            setAuthentication(claims.getSubject(), user.role());
                        }
                    } else if ("ADMIN".equals(user.role()) || "EDITOR".equals(user.role())) {
                        rejectAsInvalid(req);
                    } else {
                        setAuthentication(claims.getSubject(), user.role());
                    }
                } else {
                    setAuthentication(claims.getSubject(), tokenRole);
                }
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
                req.setAttribute("identity.invalidToken", Boolean.TRUE);
            }
        }
        chain.doFilter(req, res);
    }

    private static void setAuthentication(String subject, String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                subject, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private static void rejectAsInvalid(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        request.setAttribute("identity.invalidToken", Boolean.TRUE);
        request.setAttribute("identity.adminRejection", "INACTIVE_OR_STALE_TOKEN");
    }
}
