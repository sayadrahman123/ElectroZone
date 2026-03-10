package com.electrozone.api.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductResponse {
    private Long id;
    private String name;
    private String slug;
    private String shortDescription;
    private String description;
    private BigDecimal price;
    private BigDecimal salePrice;
    private String sku;
    private Integer stockQuantity;
    private Boolean isActive;
    private Boolean isFeatured;
    private Boolean isOnSale;
    private Boolean inStock;
    private BigDecimal effectivePrice;
    private BigDecimal avgRating;
    private Integer reviewCount;
    private Integer totalSold;
    private String model3dUrl;
    private String videoUrl;

    // Relations
    private String categoryName;
    private Long categoryId;
    private String brandName;
    private Long brandId;
    private String brandLogoUrl;

    // Images
    private String primaryImage;
    private List<ImageDto> images;

    // Specs
    private List<SpecDto> specifications;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImageDto {
        private Long id;
        private String imageUrl;
        private String altText;
        private Integer sortOrder;
        private Boolean isPrimary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SpecDto {
        private Long id;
        private String specGroup;
        private String specKey;
        private String specValue;
    }
}
