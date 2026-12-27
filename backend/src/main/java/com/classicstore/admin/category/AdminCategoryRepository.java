package com.classicstore.admin.category;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class AdminCategoryRepository {
    private static final long CATEGORY_MUTATION_LOCK_KEY = 7_104_202_613L;
    private static final RowMapper<CategoryRow> MAPPER = (rs, row) -> new CategoryRow(
            rs.getObject("id", UUID.class), rs.getObject("parent_id", UUID.class),
            rs.getString("name_ar"), rs.getString("name_en"), rs.getString("slug"),
            rs.getInt("sort_order"), rs.getBoolean("is_active"));
    private final JdbcTemplate jdbc;

    AdminCategoryRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    void lockMutations() {
        jdbc.query("SELECT pg_advisory_xact_lock(?)",
                (org.springframework.jdbc.core.ResultSetExtractor<Void>) rs -> null, CATEGORY_MUTATION_LOCK_KEY);
    }
    List<CategoryRow> findAll() {
        return jdbc.query("""
                SELECT id, parent_id, name_ar, name_en, slug, sort_order, is_active
                  FROM store.categories ORDER BY sort_order ASC, id ASC
                """, MAPPER);
    }
    Optional<CategoryRow> findById(UUID id) {
        return jdbc.query("""
                SELECT id, parent_id, name_ar, name_en, slug, sort_order, is_active
                  FROM store.categories WHERE id = ?
                """, MAPPER, id).stream().findFirst();
    }
    CategoryRow insert(String nameAr, String nameEn, String slug, UUID parentId, int sortOrder) {
        return jdbc.queryForObject("""
                INSERT INTO store.categories (name_ar, name_en, slug, parent_id, sort_order, is_active)
                VALUES (?, ?, ?, ?, ?, true)
                RETURNING id, parent_id, name_ar, name_en, slug, sort_order, is_active
                """, MAPPER, nameAr, nameEn, slug, parentId, sortOrder);
    }
    CategoryRow update(CategoryRow row) {
        return jdbc.queryForObject("""
                UPDATE store.categories
                   SET parent_id = ?, name_ar = ?, name_en = ?, slug = ?, sort_order = ?
                 WHERE id = ?
                RETURNING id, parent_id, name_ar, name_en, slug, sort_order, is_active
                """, MAPPER, row.parentId(), row.nameAr(), row.nameEn(), row.slug(), row.sortOrder(), row.id());
    }
    CategoryRow setActive(CategoryRow row, boolean active) {
        return jdbc.queryForObject("""
                UPDATE store.categories SET is_active = ? WHERE id = ?
                RETURNING id, parent_id, name_ar, name_en, slug, sort_order, is_active
                """, MAPPER, active, row.id());
    }
    boolean hasActiveChildren(UUID parentId) {
        Boolean exists = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM store.categories WHERE parent_id = ? AND is_active = true)
                """, Boolean.class, parentId);
        return Boolean.TRUE.equals(exists);
    }
    boolean hasChildren(UUID parentId) {
        Boolean exists = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM store.categories WHERE parent_id = ?)
                """, Boolean.class, parentId);
        return Boolean.TRUE.equals(exists);
    }
    boolean isDescendant(UUID ancestorId, UUID candidateId) {
        Boolean exists = jdbc.queryForObject("""
                WITH RECURSIVE descendants(id) AS (
                    SELECT id FROM store.categories WHERE parent_id = ?
                    UNION
                    SELECT c.id FROM store.categories c JOIN descendants d ON c.parent_id = d.id
                )
                SELECT EXISTS (SELECT 1 FROM descendants WHERE id = ?)
                """, Boolean.class, ancestorId, candidateId);
        return Boolean.TRUE.equals(exists);
    }
    record CategoryRow(UUID id, UUID parentId, String nameAr, String nameEn,
                       String slug, int sortOrder, boolean active) {}
}
