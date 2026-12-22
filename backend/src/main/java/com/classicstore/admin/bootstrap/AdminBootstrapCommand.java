package com.classicstore.admin.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "admin.bootstrap.enabled", havingValue = "true")
public class AdminBootstrapCommand implements CommandLineRunner {
    private final AdminBootstrapService bootstrap;

    @Value("${admin.bootstrap.email:}")
    private String email;

    @Value("${admin.bootstrap.password:}")
    private String password;

    public AdminBootstrapCommand(AdminBootstrapService bootstrap) {
        this.bootstrap = bootstrap;
    }

    @Override
    public void run(String... args) {
        if (email == null || email.isBlank()) {
            throw new IllegalStateException("ADMIN_BOOTSTRAP_EMAIL must be supplied");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN_BOOTSTRAP_PASSWORD must be supplied through a protected environment variable");
        }
        bootstrap.bootstrap(email, password);
        password = null;
        email = null;
    }
}
