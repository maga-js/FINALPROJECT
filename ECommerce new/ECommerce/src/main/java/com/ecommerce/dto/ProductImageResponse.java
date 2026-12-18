package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.core.io.Resource;

@Data
@AllArgsConstructor
public class ProductImageResponse {

    private Resource resource;
    private String contentType;
}
