package com.electrozone.api.dto.product;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String shortDescription;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private BigDecimal salePrice;
    private BigDecimal costPrice;

    @NotBlank(message = "SKU is required")
    @Size(max = 50)
    private String sku;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0)
    private Integer stockQuantity;

    private Integer lowStockThreshold;
    private Boolean isFeatured;
    private Double weight;
    private String model3dUrl;
    private String videoUrl;
    private String metaTitle;
    private String metaDescription;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private Long brandId;

    private List<SpecRequest> specifications;

    @Data
    public static class SpecRequest {
        private String specGroup;
        @NotBlank
        private String specKey;
        @NotBlank
        private String specValue;
        private Integer sortOrder;
    }
}
