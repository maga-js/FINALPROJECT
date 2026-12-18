package com.ecommerce.dto;

import com.ecommerce.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String brand;
    private String model;
    private String description;
    private BigDecimal price;
    private Integer amount;
    private String imageUrl;
    private Integer rating;
    private Long categoryId;
    private String category;
    private Long sellerId;
    private String seller;

    public static ProductResponse from(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .brand(product.getBrand())
                .model(product.getModel())
                .description(product.getDescription())
                .price(product.getPrice())
                .amount(product.getAmount())
                .imageUrl(buildImageUrl(product))
                .rating(product.getRating())
                .categoryId(product.getCategory().getId())
                .category(product.getCategory().getName())
                .sellerId(product.getSeller().getId())
                .seller(product.getSeller().getUsername())
                .build();
    }

    public static String buildImageUrl(Product product) {
        if (product.getImageUrl() == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/products/{id}/image")
                .buildAndExpand(product.getId())
                .toUriString();
    }
}
