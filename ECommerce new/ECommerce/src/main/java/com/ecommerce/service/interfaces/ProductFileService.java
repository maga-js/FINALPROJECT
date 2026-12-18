package com.ecommerce.service.interfaces;

import com.ecommerce.dto.ProductImageResponse;
import com.ecommerce.dto.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ProductFileService {

    ProductResponse uploadImage(Long productId, MultipartFile file);

    ProductImageResponse getImage(Long productId);

    void deleteImage(Long productId);
}
