package com.classicstore.admin;

import com.classicstore.admin.category.AdminCategoryService;
import com.classicstore.common.error.BusinessException;
import com.classicstore.identity.TokenService;
import com.classicstore.identity.UserRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCategoryIntegrationTest {
    private static final String PASSWORD = "StrongPassword#2026";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired TokenService tokens;
    @Autowired PasswordEncoder passwords;
    @Autowired AdminCategoryService service;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private UserRecord user(String role) {
        UUID id = UUID.randomUUID();
        String email = "category-" + id + "@example.test";
        String hash = passwords.encode(PASSWORD);
        jdbc.update("""
                INSERT INTO store.users
                    (id, email, password_hash, first_name, last_name, role,
                     is_active, must_change_password, token_version)
                VALUES (?, ?, ?, 'Category', 'Test', ?::store.user_role, true, false, 0)
                """, id, email, hash, role);
        return new UserRecord(id, email, null, hash, "Category", "Test", role, true, false, 0);
    }

    private String bearer(UserRecord user) { return "Bearer " + tokens.issue(user, "access"); }

    private String create(UserRecord actor, String name, String slug) throws Exception {
        String body = json.writeValueAsString(Map.of("nameAr", name, "slug", slug));
        return mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(actor))
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private UUID createId(UserRecord actor, String name, String slug) throws Exception {
        JsonNode node = json.readTree(create(actor, name, slug));
        return UUID.fromString(node.get("id").asText());
    }

    private long auditCount(String action, UUID actorId, String entityId) {
        return jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action = ? AND actor_user_id = ?
                   AND (? IS NULL OR entity_id = ?)
                """, Long.class, action, actorId, entityId, entityId);
    }

    @Test
    void anonymousAndNonAdminRolesCannotReadAdminCategories() throws Exception {
        mvc.perform(get("/api/v1/admin/categories")).andExpect(status().isUnauthorized());
        UserRecord customer = user("CUSTOMER");
        UserRecord warehouse = user("WAREHOUSE");
        mvc.perform(get("/api/v1/admin/categories").header("Authorization", bearer(customer)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/categories").header("Authorization", bearer(warehouse)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminAndEditorCanReadCreateAndUpdateUsingCategoryWrite() throws Exception {
        UserRecord admin = user("ADMIN");
        UserRecord editor = user("EDITOR");
        UUID id = createId(admin, "تصنيف إداري", "admin-category-" + UUID.randomUUID());

        mvc.perform(get("/api/v1/admin/categories").header("Authorization", bearer(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == '" + id + "')]").isArray());
        mvc.perform(get("/api/v1/admin/categories/" + id).header("Authorization", bearer(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));
        mvc.perform(get("/api/v1/admin/categories").header("Authorization", bearer(editor)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == '" + id + "')]").isArray());
        mvc.perform(get("/api/v1/admin/categories/" + id).header("Authorization", bearer(editor)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isActive").value(true));
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(editor))
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("nameAr", "تصنيف محرر",
                                "slug", "editor-category-" + UUID.randomUUID()))))
                .andExpect(status().isCreated());
        mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", bearer(editor))
                        .contentType(APPLICATION_JSON).content("{\"nameAr\":\"تعديل المحرر\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nameAr").value("تعديل المحرر"));
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action='CATEGORY_CREATED' AND actor_user_id=? AND entity_id=?
                """, Integer.class, admin.id(), id.toString())).isEqualTo(1);
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action='CATEGORY_UPDATED' AND actor_user_id=? AND entity_id=?
                   AND before_data->>'nameAr' <> after_data->>'nameAr'
                """, Integer.class, editor.id(), id.toString())).isEqualTo(1);
    }

    @Test
    void editorArchiveDenialIsAuditedInIndependentBestEffortTransaction() throws Exception {
        UserRecord admin = user("ADMIN");
        UserRecord editor = user("EDITOR");
        UUID id = createId(admin, "تصنيف", "editor-denied-" + UUID.randomUUID());

        mvc.perform(post("/api/v1/admin/categories/" + id + "/archive")
                        .header("Authorization", bearer(editor)))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mvc.perform(post("/api/v1/admin/categories/" + id + "/restore")
                        .header("Authorization", bearer(editor)))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action='ADMIN_ACCESS_REJECTED' AND actor_user_id=?
                   AND entity_type='HTTP_REQUEST' AND entity_id IN (?, ?)
                """, Integer.class, editor.id(),
                "/api/v1/admin/categories/" + id + "/archive",
                "/api/v1/admin/categories/" + id + "/restore")).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT is_active FROM store.categories WHERE id=?",
                Boolean.class, id)).isTrue();
    }

    @Test
    void customerAndOperationalRolesCannotCreateOrUpdateCategories() throws Exception {
        UserRecord admin = user("ADMIN");
        UserRecord customer = user("CUSTOMER");
        UserRecord warehouse = user("WAREHOUSE");
        UserRecord operations = user("OPERATIONS");
        UserRecord support = user("SUPPORT");
        UUID id = createId(admin, "موجود", "role-write-" + UUID.randomUUID());
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(customer))
                        .contentType(APPLICATION_JSON)
                        .content("{\"nameAr\":\"مرفوض\",\"slug\":\"customer-" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", bearer(warehouse))
                        .contentType(APPLICATION_JSON).content("{\"nameAr\":\"مرفوض\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(operations))
                        .contentType(APPLICATION_JSON)
                        .content("{\"nameAr\":\"مرفوض\",\"slug\":\"operations-" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", bearer(support))
                        .contentType(APPLICATION_JSON).content("{\"nameAr\":\"مرفوض\"}"))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT name_ar FROM store.categories WHERE id=?",
                String.class, id)).isEqualTo("موجود");
    }

    @Test
    void directServiceInvocationWithoutValidDatabasePermissionIsDenied() {
        UserRecord warehouse = user("WAREHOUSE");
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        warehouse.id().toString(), null,
                        List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_WAREHOUSE"))));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin/categories");
        request.setServletPath("/api/v1/admin/categories");
        assertThatThrownBy(() -> service.list(request))
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> assertThat(((BusinessException) error).getStatus().value()).isEqualTo(403));
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action='ADMIN_ACCESS_REJECTED' AND actor_user_id=?
                   AND entity_id='/api/v1/admin/categories'
                """, Integer.class, warehouse.id())).isEqualTo(1);
        SecurityContextHolder.clearContext();
        assertThatThrownBy(() -> service.list(request))
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> assertThat(((BusinessException) error).getStatus().value()).isEqualTo(403));
    }

    @Test
    void patchDistinguishesMissingFieldsFromExplicitNull() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID root = createId(admin, "جذر", "patch-root-" + UUID.randomUUID());
        String childBody = json.writeValueAsString(Map.of("nameAr", "ابن", "slug",
                "patch-child-" + UUID.randomUUID(), "parentId", root.toString(), "nameEn", "Child"));
        JsonNode child = json.readTree(mvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", bearer(admin)).contentType(APPLICATION_JSON).content(childBody))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        UUID childId = UUID.fromString(child.get("id").asText());

        mvc.perform(patch("/api/v1/admin/categories/" + childId).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"nameAr\":\"اسم جديد\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.parentId").value(root.toString()))
                .andExpect(jsonPath("$.nameEn").value("Child"));

        mvc.perform(patch("/api/v1/admin/categories/" + childId).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"nameEn\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nameEn").value(org.hamcrest.Matchers.nullValue()));

        mvc.perform(patch("/api/v1/admin/categories/" + childId).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"parentId\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.parentId").value(org.hamcrest.Matchers.nullValue()));

        for (String body : List.of("{\"nameAr\":null}", "{\"slug\":null}", "{\"sortOrder\":null}")) {
            mvc.perform(patch("/api/v1/admin/categories/" + childId).header("Authorization", bearer(admin))
                            .contentType(APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }
    }

    @Test
    void archiveStateCannotBeSetInCreateOrPatchPayload() throws Exception {
        UserRecord admin = user("ADMIN");
        for (String field : List.of("is_active", "isActive")) {
            String body = "{\"nameAr\":\"ممنوع\",\"slug\":\"blocked-" + UUID.randomUUID()
                    + "\",\"" + field + "\":false}";
            mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(admin))
                            .contentType(APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        UUID id = createId(admin, "موجود", "state-patch-" + UUID.randomUUID());
        for (String field : List.of("is_active", "isActive")) {
            mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", bearer(admin))
                            .contentType(APPLICATION_JSON).content("{\"" + field + "\":false}"))
                    .andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("SELECT is_active FROM store.categories WHERE id=?",
                Boolean.class, id)).isTrue();
    }

    @Test
    void archivedCategoryAllowsFieldEditsButRejectsReparenting() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID category = createId(admin, "قبل", "archived-edit-" + UUID.randomUUID());
        UUID parent = createId(admin, "أب", "archived-edit-parent-" + UUID.randomUUID());
        mvc.perform(post("/api/v1/admin/categories/" + category + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());

        mvc.perform(patch("/api/v1/admin/categories/" + category).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON)
                        .content("{\"nameAr\":\"بعد\",\"nameEn\":\"Edited\",\"slug\":\"archived-edited-"
                                + UUID.randomUUID() + "\",\"sortOrder\":7}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isActive").value(false))
                .andExpect(jsonPath("$.nameAr").value("بعد")).andExpect(jsonPath("$.sortOrder").value(7));

        mvc.perform(patch("/api/v1/admin/categories/" + category).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON)
                        .content("{\"parentId\":\"" + parent + "\"}"))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, category)).isNull();
    }

    @Test
    void parentChildArchiveAndRestoreRulesAreEnforced() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID parent = createId(admin, "أب", "lifecycle-parent-" + UUID.randomUUID());
        String childBody = "{\"nameAr\":\"ابن\",\"slug\":\"lifecycle-child-" + UUID.randomUUID()
                + "\",\"parentId\":\"" + parent + "\"}";
        UUID child = UUID.fromString(json.readTree(mvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", bearer(admin)).contentType(APPLICATION_JSON).content(childBody))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText());

        mvc.perform(post("/api/v1/admin/categories/" + parent + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE action='CATEGORY_ARCHIVED' AND entity_id=?
                """, Integer.class, parent.toString())).isZero();
        mvc.perform(post("/api/v1/admin/categories/" + child + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/categories/" + parent + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/categories/" + child + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isConflict());
        mvc.perform(post("/api/v1/admin/categories/" + parent + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/categories/" + child + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
    }

    @Test
    void repeatedArchiveAndRestoreReturnConflictWithoutExtraAudit() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID id = createId(admin, "تكرار", "repeat-" + UUID.randomUUID());

        mvc.perform(post("/api/v1/admin/categories/" + id + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/categories/" + id + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isConflict());
        mvc.perform(post("/api/v1/admin/categories/" + id + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/categories/" + id + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isConflict());

        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.audit_events
                 WHERE entity_type='CATEGORY' AND entity_id=?
                   AND action IN ('CATEGORY_ARCHIVED','CATEGORY_RESTORED')
                """, Integer.class, id.toString())).isEqualTo(2);
    }

    @Test
    void hierarchyRejectsThirdLevelAndCycles() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID rootA = createId(admin, "أ", "hierarchy-a-" + UUID.randomUUID());
        UUID rootB = createId(admin, "ب", "hierarchy-b-" + UUID.randomUUID());
        mvc.perform(patch("/api/v1/admin/categories/" + rootA).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"parentId\":\"" + rootB + "\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/v1/admin/categories/" + rootB).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"parentId\":\"" + rootA + "\"}"))
                .andExpect(status().isConflict());

        UUID child = UUID.fromString(json.readTree(mvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", bearer(admin)).contentType(APPLICATION_JSON)
                        .content("{\"nameAr\":\"ابن\",\"slug\":\"hierarchy-child-" + UUID.randomUUID()
                                + "\",\"parentId\":\"" + rootB + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText());
        mvc.perform(patch("/api/v1/admin/categories/" + rootA).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\"parentId\":\"" + child + "\"}"))
                .andExpect(status().isConflict());
    }


    @Test
    void archiveAndRestorePreserveProductCategoryAssociations() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID category = createId(admin, "مرتبط بمنتج", "linked-category-" + UUID.randomUUID());
        UUID product = jdbc.queryForObject("""
                INSERT INTO store.products(name_ar, name_en, slug, status)
                VALUES ('منتج مرتبط', 'Linked product', ?, 'ACTIVE') RETURNING id
                """, UUID.class, "linked-product-" + UUID.randomUUID());
        jdbc.update("INSERT INTO store.product_categories(product_id, category_id) VALUES (?, ?)",
                product, category);

        mvc.perform(post("/api/v1/admin/categories/" + category + "/archive")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.product_categories WHERE product_id=? AND category_id=?
                """, Integer.class, product, category)).isEqualTo(1);

        mvc.perform(post("/api/v1/admin/categories/" + category + "/restore")
                        .header("Authorization", bearer(admin))).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM store.product_categories WHERE product_id=? AND category_id=?
                """, Integer.class, product, category)).isEqualTo(1);
    }

    @Test
    void duplicateSlugReturnsConflict() throws Exception {
        UserRecord admin = user("ADMIN");
        String slug = "duplicate-" + UUID.randomUUID();
        createId(admin, "أول", slug);
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("nameAr", "ثاني", "slug", slug))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void auditFailureRollsBackCategoryMutation() throws Exception {
        UserRecord admin = user("ADMIN");
        String slug = "audit-rollback-" + UUID.randomUUID();
        jdbc.execute("""
                CREATE OR REPLACE FUNCTION store.reject_category_audit_insert()
                RETURNS trigger LANGUAGE plpgsql AS 'BEGIN
                  IF NEW.entity_type = ''CATEGORY'' THEN
                    RAISE EXCEPTION ''test category audit failure'';
                  END IF;
                  RETURN NEW;
                END;';
                """);
        jdbc.execute("""
                CREATE TRIGGER trg_test_reject_category_audit
                BEFORE INSERT ON store.audit_events
                FOR EACH ROW EXECUTE FUNCTION store.reject_category_audit_insert()
                """);
        try {
            mvc.perform(post("/api/v1/admin/categories").header("Authorization", bearer(admin))
                            .contentType(APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("nameAr", "لن يحفظ", "slug", slug))))
                    .andExpect(status().isInternalServerError());
        } finally {
            jdbc.execute("DROP TRIGGER trg_test_reject_category_audit ON store.audit_events");
            jdbc.execute("DROP FUNCTION store.reject_category_audit_insert()");
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM store.categories WHERE slug=?",
                Integer.class, slug)).isZero();
    }

    @Test
    void serviceLevelRejectionAuditFailureDoesNotChangeForbiddenResponse() throws Exception {
        UserRecord admin = user("ADMIN");
        UserRecord editor = user("EDITOR");
        UUID id = createId(admin, "best effort", "best-effort-" + UUID.randomUUID());
        jdbc.execute("""
                CREATE OR REPLACE FUNCTION store.reject_service_rejection_audit()
                RETURNS trigger LANGUAGE plpgsql AS 'BEGIN
                  IF NEW.action = ''ADMIN_ACCESS_REJECTED'' THEN
                    RAISE EXCEPTION ''test rejected audit failure'';
                  END IF;
                  RETURN NEW;
                END;';
                """);
        jdbc.execute("""
                CREATE TRIGGER trg_test_reject_service_rejection_audit
                BEFORE INSERT ON store.audit_events
                FOR EACH ROW EXECUTE FUNCTION store.reject_service_rejection_audit()
                """);
        try {
            mvc.perform(post("/api/v1/admin/categories/" + id + "/archive")
                            .header("Authorization", bearer(editor)))
                    .andExpect(status().isForbidden());
        } finally {
            jdbc.execute("DROP TRIGGER trg_test_reject_service_rejection_audit ON store.audit_events");
            jdbc.execute("DROP FUNCTION store.reject_service_rejection_audit()");
        }
        assertThat(jdbc.queryForObject("SELECT is_active FROM store.categories WHERE id=?",
                Boolean.class, id)).isTrue();
    }

    @Test
    void missingCategoriesAndMissingParentReturnNotFound() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID missing = UUID.randomUUID();
        String authorization = bearer(admin);

        mvc.perform(get("/api/v1/admin/categories/" + missing).header("Authorization", authorization))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/v1/admin/categories/" + missing).header("Authorization", authorization)
                        .contentType(APPLICATION_JSON).content("{\\"nameAr\\":\\"غير موجود\\\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/admin/categories/" + missing + "/archive")
                        .header("Authorization", authorization)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/admin/categories/" + missing + "/restore")
                        .header("Authorization", authorization)).andExpect(status().isNotFound());

        String body = "{\\"nameAr\\":\\"ابن بأب مفقود\\",\\"slug\\":\\"missing-parent-"
                + UUID.randomUUID() + "\\",\\"parentId\\":\\"" + missing + "\\"}";
        mvc.perform(post("/api/v1/admin/categories").header("Authorization", authorization)
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidIdsAndMalformedJsonReturnBadRequest() throws Exception {
        UserRecord admin = user("ADMIN");
        String authorization = bearer(admin);

        mvc.perform(get("/api/v1/admin/categories/not-a-uuid").header("Authorization", authorization))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/v1/admin/categories/not-a-uuid").header("Authorization", authorization)
                        .contentType(APPLICATION_JSON).content("{\\"nameAr\\":\\"x\\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/v1/admin/categories").header("Authorization", authorization)
                        .contentType(APPLICATION_JSON).content("{not-json"))
                .andExpect(status().isBadRequest());
        UUID id = createId(admin, "JSON سليم", "malformed-json-" + UUID.randomUUID());
        mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", authorization)
                        .contentType(APPLICATION_JSON).content("{not-json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void categoryCannotBeItsOwnParent() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID category = createId(admin, "جذر ذاتي", "self-parent-" + UUID.randomUUID());

        mvc.perform(patch("/api/v1/admin/categories/" + category).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\\"parentId\\":\\"" + category + "\\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));
        assertThat(jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, category)).isNull();
    }

    @Test
    void rootWithChildrenCannotBeMovedUnderAnotherRoot() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID sourceRoot = createId(admin, "الجذر المصدر", "move-root-source-" + UUID.randomUUID());
        UUID destinationRoot = createId(admin, "الجذر الوجهة", "move-root-destination-" + UUID.randomUUID());
        UUID child = createIdWithParent(admin, sourceRoot, "move-root-child-" + UUID.randomUUID());

        mvc.perform(patch("/api/v1/admin/categories/" + sourceRoot).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON)
                        .content("{\\"parentId\\":\\"" + destinationRoot + "\\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));

        assertThat(jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, sourceRoot)).isNull();
        assertThat(jdbc.queryForObject("SELECT parent_id FROM store.categories WHERE id=?",
                UUID.class, child)).isEqualTo(sourceRoot);
    }

    private UUID createIdWithParent(UserRecord actor, UUID parentId, String slug) throws Exception {
        String body = json.writeValueAsString(Map.of("nameAr", "ابن", "slug", slug, "parentId", parentId.toString()));
        JsonNode node = json.readTree(mvc.perform(post("/api/v1/admin/categories")
                        .header("Authorization", bearer(actor)).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        return UUID.fromString(node.get("id").asText());
    }

    @Test
    void categoryAuditSnapshotsContainExactlySevenAllowlistedFields() throws Exception {
        UserRecord admin = user("ADMIN");
        UUID id = createId(admin, "قبل", "audit-fields-" + UUID.randomUUID());
        mvc.perform(patch("/api/v1/admin/categories/" + id).header("Authorization", bearer(admin))
                        .contentType(APPLICATION_JSON).content("{\\"nameAr\\":\\"بعد\\"}"))
                .andExpect(status().isOk());

        List<String> expected = List.of("id", "isActive", "nameAr", "nameEn",
                "parentId", "slug", "sortOrder");
        List<String> beforeKeys = jdbc.queryForList("""
                SELECT field_name
                  FROM store.audit_events e
                  CROSS JOIN LATERAL jsonb_object_keys(e.before_data) AS fields(field_name)
                 WHERE e.entity_type='CATEGORY' AND e.entity_id=? AND e.action='CATEGORY_UPDATED'
                 ORDER BY field_name
                """, String.class, id.toString());
        List<String> afterKeys = jdbc.queryForList("""
                SELECT field_name
                  FROM store.audit_events e
                  CROSS JOIN LATERAL jsonb_object_keys(e.after_data) AS fields(field_name)
                 WHERE e.entity_type='CATEGORY' AND e.entity_id=? AND e.action='CATEGORY_UPDATED'
                 ORDER BY field_name
                """, String.class, id.toString());
        assertThat(beforeKeys).containsExactlyElementsOf(expected);
        assertThat(afterKeys).containsExactlyElementsOf(expected);
    }

}
