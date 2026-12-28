package com.classicstore.admin.category;

import com.classicstore.common.error.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AdminCategoryDtos {
    private static final Set<String> ALLOWED = Set.of("nameAr", "nameEn", "slug", "parentId", "sortOrder");
    private AdminCategoryDtos() {}

    public record CategoryResponse(UUID id, UUID parentId, String nameAr, String nameEn,
                                   String slug, int sortOrder, boolean isActive) {}
    public record CreateInput(String nameAr, String nameEn, String slug, UUID parentId, int sortOrder) {}
    public record PatchInput(boolean nameArPresent, String nameAr, boolean nameEnPresent, String nameEn,
                             boolean slugPresent, String slug, boolean parentIdPresent, UUID parentId,
                             boolean sortOrderPresent, Integer sortOrder) {
        public boolean isEmpty() {
            return !nameArPresent && !nameEnPresent && !slugPresent && !parentIdPresent && !sortOrderPresent;
        }
    }

    public static CreateInput parseCreate(JsonNode body) {
        requireObject(body);
        rejectUnknownFields(body);
        return new CreateInput(requiredText(body, "nameAr"), nullableText(body, "nameEn"),
                requiredText(body, "slug"), nullableUuid(body, "parentId"), optionalInteger(body, "sortOrder", 0));
    }

    public static PatchInput parsePatch(JsonNode body) {
        requireObject(body);
        rejectUnknownFields(body);
        PatchInput input = new PatchInput(
                body.has("nameAr"), body.has("nameAr") ? requiredText(body, "nameAr") : null,
                body.has("nameEn"), body.has("nameEn") ? nullableText(body, "nameEn") : null,
                body.has("slug"), body.has("slug") ? requiredText(body, "slug") : null,
                body.has("parentId"), body.has("parentId") ? nullableUuid(body, "parentId") : null,
                body.has("sortOrder"), body.has("sortOrder") ? requiredInteger(body, "sortOrder") : null);
        if (input.isEmpty()) throw invalid("body");
        return input;
    }

    private static void requireObject(JsonNode body) {
        if (body == null || !body.isObject()) throw invalid("body");
    }
    private static void rejectUnknownFields(JsonNode body) {
        Iterator<String> names = body.fieldNames();
        while (names.hasNext()) {
            String name = names.next();
            if ("is_active".equals(name) || "isActive".equals(name) || !ALLOWED.contains(name)) throw invalid(name);
        }
    }
    private static String requiredText(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || !value.isTextual() || value.textValue().trim().isEmpty()) throw invalid(field);
        return value.textValue().trim();
    }
    private static String nullableText(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || value.isNull()) return null;
        if (!value.isTextual()) throw invalid(field);
        String text = value.textValue().trim();
        return text.isEmpty() ? null : text;
    }
    private static UUID nullableUuid(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || value.isNull()) return null;
        if (!value.isTextual()) throw invalid(field);
        try { return UUID.fromString(value.textValue()); }
        catch (IllegalArgumentException ex) { throw invalid(field); }
    }
    private static int optionalInteger(JsonNode body, String field, int defaultValue) {
        return body.has(field) ? requiredInteger(body, field) : defaultValue;
    }
    private static int requiredInteger(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value == null || value.isNull() || !value.isIntegralNumber() || !value.canConvertToInt()) throw invalid(field);
        return value.intValue();
    }
    private static BusinessException invalid(String field) {
        return new BusinessException("VALIDATION_ERROR", "البيانات المدخلة غير صحيحة",
                "Invalid input data", HttpStatus.BAD_REQUEST, Map.of("field", field));
    }
}
