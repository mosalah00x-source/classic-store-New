package com.classicstore.admin.category;

import com.classicstore.admin.category.AdminCategoryDtos.CategoryResponse;
import com.classicstore.admin.category.AdminCategoryDtos.CreateInput;
import com.classicstore.admin.category.AdminCategoryDtos.PatchInput;
import com.classicstore.admin.security.AdminPermissionService;
import com.classicstore.audit.AuditEventWriter;
import com.classicstore.common.error.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class AdminCategoryService {
    private final AdminCategoryRepository repository;
    private final AdminPermissionService permissions;
    private final AuditEventWriter audit;

    public AdminCategoryService(AdminCategoryRepository repository,
                                AdminPermissionService permissions,
                                AuditEventWriter audit) {
        this.repository = repository;
        this.permissions = permissions;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(HttpServletRequest request) {
        permissions.requirePermission("CATEGORY_WRITE", request);
        return repository.findAll().stream().map(AdminCategoryService::response).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse get(String rawId, HttpServletRequest request) {
        permissions.requirePermission("CATEGORY_WRITE", request);
        return response(repository.findById(parseId(rawId)).orElseThrow(AdminCategoryService::notFound));
    }

    @Transactional
    public CategoryResponse create(JsonNode body, HttpServletRequest request) {
        AdminPermissionService.Actor actor = permissions.requirePermission("CATEGORY_WRITE", request);
        CreateInput input = AdminCategoryDtos.parseCreate(body);
        repository.lockMutations();
        validateParent(input.parentId(), null);
        try {
            AdminCategoryRepository.CategoryRow created = repository.insert(input.nameAr(),
                    input.nameEn(), input.slug(), input.parentId(), input.sortOrder());
            audit.categoryMutation(actor.id(), actor.role(), "CATEGORY_CREATED", created.id(),
                    correlationId(request), null, snapshot(created));
            return response(created);
        } catch (DataIntegrityViolationException ex) {
            if (isUniqueViolation(ex)) throw conflict("A category with this slug already exists");
            throw ex;
        }
    }

    @Transactional
    public CategoryResponse update(String rawId, JsonNode body, HttpServletRequest request) {
        AdminPermissionService.Actor actor = permissions.requirePermission("CATEGORY_WRITE", request);
        UUID id = parseId(rawId);
        PatchInput patch = AdminCategoryDtos.parsePatch(body);
        repository.lockMutations();
        AdminCategoryRepository.CategoryRow current = repository.findById(id)
                .orElseThrow(AdminCategoryService::notFound);

        UUID parentId = patch.parentIdPresent() ? patch.parentId() : current.parentId();
        if (!current.active() && patch.parentIdPresent() && !Objects.equals(parentId, current.parentId())) {
            throw conflict("Archived categories cannot be reparented");
        }
        if (patch.parentIdPresent() && !Objects.equals(parentId, current.parentId())) validateParent(parentId, id);
        if (parentId != null && !Objects.equals(parentId, current.parentId()) && repository.hasChildren(id)) {
            throw conflict("A category with children cannot be moved below another category");
        }

        AdminCategoryRepository.CategoryRow updated = new AdminCategoryRepository.CategoryRow(
                current.id(), parentId,
                patch.nameArPresent() ? patch.nameAr() : current.nameAr(),
                patch.nameEnPresent() ? patch.nameEn() : current.nameEn(),
                patch.slugPresent() ? patch.slug() : current.slug(),
                patch.sortOrderPresent() ? patch.sortOrder() : current.sortOrder(),
                current.active());

        if (sameValues(current, updated)) return response(current);
        try {
            AdminCategoryRepository.CategoryRow saved = repository.update(updated);
            audit.categoryMutation(actor.id(), actor.role(), "CATEGORY_UPDATED", saved.id(),
                    correlationId(request), snapshot(current), snapshot(saved));
            return response(saved);
        } catch (DataIntegrityViolationException ex) {
            if (isUniqueViolation(ex)) throw conflict("A category with this slug already exists");
            throw ex;
        }
    }

    @Transactional
    public CategoryResponse archive(String rawId, HttpServletRequest request) {
        AdminPermissionService.Actor actor = permissions.requireAdmin(request);
        UUID id = parseId(rawId);
        repository.lockMutations();
        AdminCategoryRepository.CategoryRow current = repository.findById(id)
                .orElseThrow(AdminCategoryService::notFound);
        if (!current.active()) throw conflict("Category is already archived");
        if (repository.hasActiveChildren(id)) throw conflict("Archive active child categories first");
        AdminCategoryRepository.CategoryRow archived = repository.setActive(current, false);
        audit.categoryMutation(actor.id(), actor.role(), "CATEGORY_ARCHIVED", archived.id(),
                correlationId(request), snapshot(current), snapshot(archived));
        return response(archived);
    }

    @Transactional
    public CategoryResponse restore(String rawId, HttpServletRequest request) {
        AdminPermissionService.Actor actor = permissions.requireAdmin(request);
        UUID id = parseId(rawId);
        repository.lockMutations();
        AdminCategoryRepository.CategoryRow current = repository.findById(id)
                .orElseThrow(AdminCategoryService::notFound);
        if (current.active()) throw conflict("Category is already active");
        if (current.parentId() != null) {
            AdminCategoryRepository.CategoryRow parent = repository.findById(current.parentId())
                    .orElseThrow(AdminCategoryService::notFound);
            if (!parent.active()) throw conflict("Restore the parent category first");
        }
        AdminCategoryRepository.CategoryRow restored = repository.setActive(current, true);
        audit.categoryMutation(actor.id(), actor.role(), "CATEGORY_RESTORED", restored.id(),
                correlationId(request), snapshot(current), snapshot(restored));
        return response(restored);
    }

    private void validateParent(UUID parentId, UUID categoryId) {
        if (parentId == null) return;
        if (parentId.equals(categoryId)) throw conflict("A category cannot be its own parent");
        AdminCategoryRepository.CategoryRow parent = repository.findById(parentId)
                .orElseThrow(AdminCategoryService::notFound);
        if (!parent.active()) throw conflict("The selected parent category is archived");
        if (parent.parentId() != null) throw conflict("Categories may have at most two levels");
        if (categoryId != null && repository.isDescendant(categoryId, parentId)) {
            throw conflict("The selected parent would create a category cycle");
        }
    }

    private static boolean sameValues(AdminCategoryRepository.CategoryRow a,
                                      AdminCategoryRepository.CategoryRow b) {
        return Objects.equals(a.parentId(), b.parentId()) && a.nameAr().equals(b.nameAr())
                && Objects.equals(a.nameEn(), b.nameEn()) && a.slug().equals(b.slug())
                && a.sortOrder() == b.sortOrder() && a.active() == b.active();
    }

    private static Map<String, Object> snapshot(AdminCategoryRepository.CategoryRow row) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", row.id());
        data.put("parentId", row.parentId());
        data.put("nameAr", row.nameAr());
        data.put("nameEn", row.nameEn());
        data.put("slug", row.slug());
        data.put("sortOrder", row.sortOrder());
        data.put("isActive", row.active());
        return data;
    }

    private static CategoryResponse response(AdminCategoryRepository.CategoryRow row) {
        return new CategoryResponse(row.id(), row.parentId(), row.nameAr(), row.nameEn(),
                row.slug(), row.sortOrder(), row.active());
    }

    private static String correlationId(HttpServletRequest request) {
        Object value = request == null ? null : request.getAttribute("traceId");
        return value == null ? null : value.toString();
    }

    private static UUID parseId(String value) {
        try { return UUID.fromString(value); }
        catch (RuntimeException ex) {
            throw new BusinessException("VALIDATION_ERROR", "البيانات المدخلة غير صحيحة",
                    "Invalid input data", HttpStatus.BAD_REQUEST, Map.of("field", "id"));
        }
    }

    private static boolean isUniqueViolation(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof SQLException sql && "23505".equals(sql.getSQLState())) return true;
            current = current.getCause();
        }
        return false;
    }

    private static BusinessException notFound() {
        return new BusinessException("NOT_FOUND", "التصنيف غير موجود",
                "Category not found", HttpStatus.NOT_FOUND, Map.of());
    }

    private static BusinessException conflict(String message) {
        return new BusinessException("CONFLICT", "يوجد تعارض مع حالة التصنيف",
                message, HttpStatus.CONFLICT, Map.of());
    }
}
