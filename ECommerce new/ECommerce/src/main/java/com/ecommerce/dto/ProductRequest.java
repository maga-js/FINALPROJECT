package com.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequest {

    @NotBlank(message = "Brand must not be empty")
    private String brand;

    @NotBlank(message = "Model must not be empty")
    private String model;

    @NotBlank(message = "Description must not be empty")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
    private BigDecimal price;

    @NotNull(message = "Amount is required")
    @Min(value = 0, message = "Amount must not be negative")
    private Integer amount;

    @Min(value = 0, message = "Rating must not be negative")
    @Max(value = 100, message = "Rating must not be greater than 100")
    private Integer rating;

    @NotNull(message = "Category is required")
    private Long categoryId;
}
