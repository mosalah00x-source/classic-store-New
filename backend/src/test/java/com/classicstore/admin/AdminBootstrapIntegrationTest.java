package com.classicstore.admin;

import com.classicstore.admin.bootstrap.AdminBootstrapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
class AdminBootstrapIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired AdminBootstrapService bootstrap;
    @Autowired JdbcTemplate jdbc;

    @Test
    void bootstrapRejectsPasswordsOutsideExistingLengthPolicy() {
        assertThatThrownBy(() -> bootstrap.bootstrap("short-admin@example.test", "Short#123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10 to 72");
        assertThatThrownBy(() -> bootstrap.bootstrap("long-admin@example.test", "x".repeat(73)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10 to 72");
    }

    @Test
    void concurrentBootstrapCreatesExactlyOneAdminAndOneAuditEvent() throws Exception {
        jdbc.execute("""
                CREATE OR REPLACE FUNCTION store.reject_test_bootstrap_audit()
                RETURNS trigger LANGUAGE plpgsql AS 'BEGIN RAISE EXCEPTION ''test bootstrap audit failure''; END;';
                """);
        jdbc.execute("""
                CREATE TRIGGER trg_test_reject_bootstrap_audit
                BEFORE INSERT ON store.audit_events
                FOR EACH ROW EXECUTE FUNCTION store.reject_test_bootstrap_audit()
                """);
        try {
            assertThatThrownBy(() ->
                    bootstrap.bootstrap("rollback-admin@example.test", "integration-" + System.nanoTime()))
                    .isInstanceOf(RuntimeException.class);
        } finally {
            jdbc.execute("DROP TRIGGER trg_test_reject_bootstrap_audit ON store.audit_events");
            jdbc.execute("DROP FUNCTION store.reject_test_bootstrap_audit()");
        }
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM store.users WHERE role='ADMIN'", Integer.class)).isZero();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = pool.submit(() -> attempt(ready, start));
            Future<Boolean> second = pool.submit(() -> attempt(ready, start));
            ready.await();
            start.countDown();

            int successes = (first.get() ? 1 : 0) + (second.get() ? 1 : 0);
            assertThat(successes).isEqualTo(1);
            assertThat(jdbc.queryForObject(
                    "SELECT count(*) FROM store.users WHERE role='ADMIN'", Integer.class))
                    .isEqualTo(1);
            assertThat(jdbc.queryForObject(
                    "SELECT count(*) FROM store.audit_events WHERE action='ADMIN_BOOTSTRAP_SUCCESS'",
                    Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject(
                    "SELECT must_change_password FROM store.users WHERE role='ADMIN'",
                    Boolean.class)).isTrue();
            assertThat(jdbc.queryForObject(
                    "SELECT token_version FROM store.users WHERE role='ADMIN'", Long.class))
                    .isZero();
        } finally {
            pool.shutdownNow();
        }
    }

    private boolean attempt(CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        start.await();
        try {
            bootstrap.bootstrap("first-admin@example.test", "integration-" + System.nanoTime());
            return true;
        } catch (IllegalStateException expectedLoser) {
            return false;
        }
    }
}
