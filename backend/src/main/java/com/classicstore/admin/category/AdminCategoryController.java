package com.classicstore.admin.category;

import com.classicstore.admin.category.AdminCategoryDtos.CategoryResponse;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
public class AdminCategoryController {
    private final AdminCategoryService service;

    public AdminCategoryController(AdminCategoryService service) { this.service = service; }

    @GetMapping
    public List<CategoryResponse> list(HttpServletRequest request) { return service.list(request); }

    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable String id, HttpServletRequest request) {
        return service.get(id, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@RequestBody JsonNode body, HttpServletRequest request) {
        return service.create(body, request);
    }

    @PatchMapping("/{id}")
    public CategoryResponse update(@PathVariable String id, @RequestBody JsonNode body,
                                   HttpServletRequest request) {
        return service.update(id, body, request);
    }

    @PostMapping("/{id}/archive")
    public CategoryResponse archive(@PathVariable String id, HttpServletRequest request) {
        return service.archive(id, request);
    }

    @PostMapping("/{id}/restore")
    public CategoryResponse restore(@PathVariable String id, HttpServletRequest request) {
        return service.restore(id, request);
    }
}
