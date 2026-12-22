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
                String authorityRole = tokenRole;
                if ((req.getRequestURI().equals("/api/v1/admin") || req.getRequestURI().startsWith("/api/v1/admin/"))) {
                    UUID userId = tokens.subject(claims);
                    UserRecord user = users.byId(userId).orElse(null);
                    if (user == null || !user.active()) {
                        rejectAsInvalid(req);
                        chain.doFilter(req, res);
                        return;
                    }

                    boolean adminToken = "ADMIN".equals(tokenRole) || "EDITOR".equals(tokenRole);
                    boolean adminAccount = "ADMIN".equals(user.role()) || "EDITOR".equals(user.role());
                    if (adminToken || adminAccount) {
                        Object version = claims.get("token_version");
                        if (!(version instanceof Number number)
                                || number.longValue() != user.tokenVersion()) {
                            rejectAsInvalid(req);
                            chain.doFilter(req, res);
                            return;
                        }
                        if (!adminAccount || !user.role().equals(tokenRole)
                                || user.mustChangePassword()) {
                            req.setAttribute("identity.adminRejection",
                                    user.mustChangePassword() ? "MUST_CHANGE_PASSWORD" : "ROLE_CHANGED");
                            authorityRole = "ADMIN_BLOCKED";
                        } else {
                            authorityRole = user.role();
                        }
                    } else {
                        authorityRole = user.role();
                    }
                }

                var auth = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + authorityRole)));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
                req.setAttribute("identity.invalidToken", Boolean.TRUE);
            }
        }
        chain.doFilter(req, res);
    }

    private static void rejectAsInvalid(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        request.setAttribute("identity.invalidToken", Boolean.TRUE);
        request.setAttribute("identity.adminRejection", "INACTIVE_OR_STALE_TOKEN");
    }
}
