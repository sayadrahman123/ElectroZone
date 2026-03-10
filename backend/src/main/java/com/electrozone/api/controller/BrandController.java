package com.electrozone.api.controller;

import com.electrozone.api.dto.ApiResponse;
import com.electrozone.api.entity.Brand;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandRepository brandRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllBrands() {
        List<Map<String, Object>> brands = brandRepository.findByIsActiveTrue().stream()
                .map(this::mapBrand)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(brands));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBrandById(@PathVariable Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", id));
        return ResponseEntity.ok(ApiResponse.success(mapBrand(brand)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBrandBySlug(@PathVariable String slug) {
        Brand brand = brandRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", "slug", slug));
        return ResponseEntity.ok(ApiResponse.success(mapBrand(brand)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBrand(@RequestBody Map<String, String> request) {
        Brand brand = Brand.builder()
                .name(request.get("name"))
                .slug(request.get("name").toLowerCase().replaceAll("[^a-z0-9\\s-]", "").replaceAll("\\s+", "-"))
                .logoUrl(request.get("logoUrl"))
                .description(request.get("description"))
                .build();
        brand = brandRepository.save(brand);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Brand created", mapBrand(brand)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBrand(
            @PathVariable Long id, @RequestBody Map<String, String> request) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand", "id", id));
        if (request.containsKey("name"))
            brand.setName(request.get("name"));
        if (request.containsKey("logoUrl"))
            brand.setLogoUrl(request.get("logoUrl"));
        if (request.containsKey("description"))
            brand.setDescription(request.get("description"));
        brand = brandRepository.save(brand);
        return ResponseEntity.ok(ApiResponse.success("Brand updated", mapBrand(brand)));
    }

    private Map<String, Object> mapBrand(Brand brand) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", brand.getId());
        map.put("name", brand.getName());
        map.put("slug", brand.getSlug());
        map.put("logoUrl", brand.getLogoUrl());
        map.put("description", brand.getDescription());
        return map;
    }
}
