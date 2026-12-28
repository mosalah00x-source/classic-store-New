package com.classicstore.admin;

import com.classicstore.identity.TokenService;
import com.classicstore.identity.UserRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCategoryConcurrencyIntegrationTest {
    private static final String PASSWORD = "StrongPassword#2026";
    private static final long CATEGORY_MUTATION_LOCK_KEY = 7_104_202_613L;

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired TokenService tokens;
    @Autowired PasswordEncoder passwords;
    @Autowired DataSource dataSource;

    private UserRecord admin() {
        UUID id = UUID.randomUUID();
        String email = "category-concurrency-" + id + "@example.test";
        String hash = passwords.encode(PASSWORD);
        jdbc.update("""
                INSERT INTO store.users
                    (id, email, password_hash, first_name, last_name, role,
                     is_active, must_change_password, token_version)
                VALUES (?, ?, ?, 'Concurrent', 'Admin', 'ADMIN', true, false, 0)
                """, id, email, hash);
        return new UserRecord(id, email, null, hash, "Concurrent", "Admin", "ADMIN", true, false, 0);
    }

    private UUID create(UserRecord actor, String slug) throws Exception {
        String body = json.writeValueAsString(Map.of("nameAr", "تصنيف متزامن", "slug", slug));
        String response = mvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", bearer(actor)).contentType(APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(json.readTree(response).get("id").asText());
    }

    private String bearer(UserRecord actor) { return "Bearer " + tokens.issue(actor, "access"); }

    private int simultaneous(ExecutorService pool, CountDownLatch ready, CountDownLatch start,
                             java.util.concurrent.Callable<Integer> action) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("Concurrent test start timed out");
        return action.call();
    }

    @Test
    void concurrentChildCreateAndParentArchiveCannotBothSucceed() throws Exception {
        UserRecord actor = admin();
        UUID parent = create(actor, "concurrent-parent-" + UUID.randomUUID());
        String childBody = json.writeValueAsString(Map.of("nameAr", "ابن متزامن",
                "slug", "concurrent-child-" + UUID.randomUUID(), "parentId", parent.toString()));
        String authorization = bearer(actor);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        int createStatus;
        int archiveStatus;
        try {
            Future<Integer> create = pool.submit(() -> simultaneous(pool, ready, start, () ->
                    mvc.perform(post("/api/v1/admin/categories").header("Authorization", authorization)
                                    .contentType(APPLICATION_JSON).content(childBody))
                            .andReturn().getResponse().getStatus()));
            Future<Integer> archive = pool.submit(() -> simultaneous(pool, ready, start, () ->
                    mvc.perform(post("/api/v1/admin/categories/" + parent + "/archive")
                                    .header("Authorization", authorization))
                            .andReturn().getResponse().getStatus()));
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            createStatus = create.get(30, TimeUnit.SECONDS);
            archiveStatus = archive.get(30, TimeUnit.SECONDS);
            assertThat((createStatus == 201 && archiveStatus == 409)
                    || (createStatus == 409 && archiveStatus == 200))
                    .as("either child creation wins and blocks archive, or archive wins and blocks child creation")
                    .isTrue();
        } finally {
            pool.shutdownNow();
        }

        boolean active = jdbc.queryForObject("SELECT is_active FROM store.categories WHERE id=?",
                Boolean.class, parent);
        int activeChildren = jdbc.queryForObject("""
                SELECT count(*) FROM store.categories WHERE parent_id=? AND is_active=true
                """, Integer.class, parent);
        if (createStatus == 201) {
            assertThat(active).isTrue();
            assertThat(activeChildren).isEqualTo(1);
        } else {
            assertThat(active).isFalse();
            assertThat(activeChildren).isZero();
        }
    }

    @Test
    void concurrentOpposingReparentOperationsCannotCreateCycle() throws Exception {
        UserRecord actor = admin();
        UUID first = create(actor, "concurrent-cycle-a-" + UUID.randomUUID());
        UUID second = create(actor, "concurrent-cycle-b-" + UUID.randomUUID());
        String authorization = bearer(actor);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Integer> moveFirst = pool.submit(() -> simultaneous(pool, ready, start, () ->
                    mvc.perform(patch("/api/v1/admin/categories/" + first)
                                    .header("Authorization", authorization).contentType(APPLICATION_JSON)
                                    .content("{\"parentId\":\"" + second + "\"}"))
                            .andReturn().getResponse().getStatus()));
            Future<Integer> moveSecond = pool.submit(() -> simultaneous(pool, ready, start, () ->
                    mvc.perform(patch("/api/v1/admin/categories/" + second)
                                    .header("Authorization", authorization).contentType(APPLICATION_JSON)
                                    .content("{\"parentId\":\"" + first + "\"}"))
                            .andReturn().getResponse().getStatus()));
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            int firstStatus = moveFirst.get(30, TimeUnit.SECONDS);
            int secondStatus = moveSecond.get(30, TimeUnit.SECONDS);
            assertThat(java.util.List.of(firstStatus, secondStatus)).containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }

        Integer parentCount = jdbc.queryForObject("""
                SELECT count(*) FROM store.categories
                 WHERE id IN (?, ?) AND parent_id IS NOT NULL
                """, Integer.class, first, second);
        assertThat(parentCount).isEqualTo(1);
        UUID firstParent = jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, first);
        UUID secondParent = jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, second);
        assertThat(firstParent == null || secondParent == null).isTrue();
    }

    private void assertMutationWaitsForAdvisoryLock(java.util.concurrent.Callable<Integer> request,
                                                    int expectedStatus) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try (Connection lockConnection = dataSource.getConnection()) {
            lockConnection.setAutoCommit(true);
            try (PreparedStatement acquire = lockConnection.prepareStatement("SELECT pg_advisory_lock(?)")) {
                acquire.setLong(1, CATEGORY_MUTATION_LOCK_KEY);
                acquire.execute();
            }

            Future<Integer> response = executor.submit(request);
            boolean observedWaitingBackend = false;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            try {
                while (System.nanoTime() < deadline) {
                    Integer waiting = jdbc.queryForObject("""
                            SELECT count(*)
                              FROM pg_stat_activity
                             WHERE datname = current_database()
                               AND pid <> pg_backend_pid()
                               AND wait_event_type = 'Lock'
                               AND wait_event = 'advisory'
                               AND query LIKE '%pg_advisory_xact_lock%'
                            """, Integer.class);
                    if (waiting != null && waiting > 0) {
                        observedWaitingBackend = true;
                        break;
                    }
                    if (response.isDone()) break;
                    Thread.sleep(50);
                }
                assertThat(observedWaitingBackend)
                        .as("the HTTP mutation must reach and wait on the category advisory lock")
                        .isTrue();
            } finally {
                try (PreparedStatement release = lockConnection.prepareStatement("SELECT pg_advisory_unlock(?)")) {
                    release.setLong(1, CATEGORY_MUTATION_LOCK_KEY);
                    release.execute();
                }
            }
            assertThat(response.get(20, TimeUnit.SECONDS)).isEqualTo(expectedStatus);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void createPatchArchiveAndRestoreWaitForTheSameIndependentAdvisoryLock() throws Exception {
        UserRecord actor = admin();
        String authorization = bearer(actor);
        UUID patchTarget = create(actor, "lock-patch-" + UUID.randomUUID());
        UUID archiveTarget = create(actor, "lock-archive-" + UUID.randomUUID());
        UUID restoreTarget = create(actor, "lock-restore-" + UUID.randomUUID());
        mvc.perform(post("/api/v1/admin/categories/" + restoreTarget + "/archive")
                        .header("Authorization", authorization))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());

        assertMutationWaitsForAdvisoryLock(() ->
                mvc.perform(post("/api/v1/admin/categories").header("Authorization", authorization)
                                .contentType(APPLICATION_JSON)
                                .content(json.writeValueAsString(Map.of("nameAr", "Create under lock",
                                        "slug", "lock-create-" + UUID.randomUUID()))))
                        .andReturn().getResponse().getStatus(), 201);

        assertMutationWaitsForAdvisoryLock(() ->
                mvc.perform(patch("/api/v1/admin/categories/" + patchTarget)
                                .header("Authorization", authorization).contentType(APPLICATION_JSON)
                                .content("{\"nameAr\":\"Patch under lock\"}"))
                        .andReturn().getResponse().getStatus(), 200);

        assertMutationWaitsForAdvisoryLock(() ->
                mvc.perform(post("/api/v1/admin/categories/" + archiveTarget + "/archive")
                                .header("Authorization", authorization))
                        .andReturn().getResponse().getStatus(), 200);

        assertMutationWaitsForAdvisoryLock(() ->
                mvc.perform(post("/api/v1/admin/categories/" + restoreTarget + "/restore")
                                .header("Authorization", authorization))
                        .andReturn().getResponse().getStatus(), 200);
    }

}
