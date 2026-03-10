package com.electrozone.api.controller;

import com.electrozone.api.dto.ApiResponse;
import com.electrozone.api.entity.Category;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllCategories() {
        List<Category> roots = categoryRepository.findRootCategories();
        List<Map<String, Object>> result = roots.stream()
                .map(this::mapCategory)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategoryById(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return ResponseEntity.ok(ApiResponse.success(mapCategory(category)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCategoryBySlug(@PathVariable String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));
        return ResponseEntity.ok(ApiResponse.success(mapCategory(category)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createCategory(@RequestBody Map<String, Object> request) {
        Category category = new Category();
        category.setName((String) request.get("name"));
        category.setSlug(generateSlug((String) request.get("name")));
        category.setDescription((String) request.get("description"));
        category.setImageUrl((String) request.get("imageUrl"));
        category.setIconName((String) request.get("iconName"));
        if (request.get("sortOrder") != null) {
            category.setSortOrder(Integer.parseInt(request.get("sortOrder").toString()));
        }
        if (request.get("parentId") != null) {
            Long parentId = Long.valueOf(request.get("parentId").toString());
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", parentId));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", mapCategory(category)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCategory(
            @PathVariable Long id, @RequestBody Map<String, Object> request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (request.containsKey("name"))
            category.setName((String) request.get("name"));
        if (request.containsKey("description"))
            category.setDescription((String) request.get("description"));
        if (request.containsKey("imageUrl"))
            category.setImageUrl((String) request.get("imageUrl"));
        if (request.containsKey("iconName"))
            category.setIconName((String) request.get("iconName"));
        if (request.containsKey("sortOrder"))
            category.setSortOrder(Integer.parseInt(request.get("sortOrder").toString()));
        if (request.containsKey("isActive"))
            category.setIsActive((Boolean) request.get("isActive"));

        category = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.success("Category updated", mapCategory(category)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        category.setIsActive(false);
        categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.success("Category deleted"));
    }

    private Map<String, Object> mapCategory(Category category) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", category.getId());
        map.put("name", category.getName());
        map.put("slug", category.getSlug());
        map.put("description", category.getDescription());
        map.put("imageUrl", category.getImageUrl());
        map.put("iconName", category.getIconName());
        map.put("sortOrder", category.getSortOrder());
        map.put("isActive", category.getIsActive());
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            map.put("children", category.getChildren().stream()
                    .filter(Category::getIsActive)
                    .map(this::mapCategory)
                    .collect(Collectors.toList()));
        }
        return map;
    }

    private String generateSlug(String name) {
        String slug = name.toLowerCase().replaceAll("[^a-z0-9\\s-]", "").replaceAll("\\s+", "-").replaceAll("-+", "-")
                .trim();
        if (categoryRepository.existsBySlug(slug))
            slug = slug + "-" + System.currentTimeMillis();
        return slug;
    }
}
