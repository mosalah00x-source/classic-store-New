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

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired TokenService tokens;
    @Autowired PasswordEncoder passwords;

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
            int createStatus = create.get(30, TimeUnit.SECONDS);
            int archiveStatus = archive.get(30, TimeUnit.SECONDS);
            assertThat(java.util.List.of(createStatus, archiveStatus)).containsExactlyInAnyOrder(201, 409);
        } finally {
            pool.shutdownNow();
        }

        boolean active = jdbc.queryForObject("SELECT is_active FROM store.categories WHERE id=?",
                Boolean.class, parent);
        int activeChildren = jdbc.queryForObject("""
                SELECT count(*) FROM store.categories WHERE parent_id=? AND is_active=true
                """, Integer.class, parent);
        assertThat(active && activeChildren > 0 || !active && activeChildren == 0).isTrue();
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
}
