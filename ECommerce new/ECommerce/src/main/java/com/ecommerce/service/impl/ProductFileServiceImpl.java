package com.ecommerce.service.impl;

import com.ecommerce.dto.ProductImageResponse;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.FileTooLargeException;
import com.ecommerce.exception.ImageNotFoundException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.exception.UnsupportedFileTypeException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.interfaces.ProductFileService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductFileServiceImpl implements ProductFileService {

    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final ProductRepository productRepository;
    private final CurrentUser currentUser;

    @Value("${app.upload-dir}")
    private String uploadDir;

    private Path root;

    @PostConstruct
    public void init() throws IOException {
        root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    @Override
    @Transactional
    public ProductResponse uploadImage(Long productId, MultipartFile file) {
        Product product = findProduct(productId);
        currentUser.assertCanManage(product);

        String extension = validate(file);
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = root.resolve(fileName).normalize();

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the image", e);
        }

        deleteFileQuietly(product.getImageUrl());

        product.setImageUrl(Paths.get(uploadDir, fileName).toString().replace('\\', '/'));
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductImageResponse getImage(Long productId) {
        Product product = findProduct(productId);
        if (product.getImageUrl() == null) {
            throw new ImageNotFoundException("Product " + productId + " has no image");
        }

        Path file = Paths.get(product.getImageUrl()).toAbsolutePath().normalize();
        if (!file.startsWith(root) || !Files.exists(file)) {
            throw new ImageNotFoundException("Image file not found for product " + productId);
        }

        try {
            Resource resource = new UrlResource(file.toUri());
            String name = file.getFileName().toString().toLowerCase();
            String contentType = name.endsWith(".png") ? "image/png" : "image/jpeg";
            return new ProductImageResponse(resource, contentType);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the image", e);
        }
    }

    @Override
    @Transactional
    public void deleteImage(Long productId) {
        Product product = findProduct(productId);
        currentUser.assertCanManage(product);

        if (product.getImageUrl() == null) {
            throw new ImageNotFoundException("Product " + productId + " has no image");
        }
        deleteFileQuietly(product.getImageUrl());
        product.setImageUrl(null);
        productRepository.save(product);
    }

    private String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new FileTooLargeException("File is too large. Maximum allowed size is 5 MB");
        }

        String original = file.getOriginalFilename();
        String extension = "";
        if (original != null && original.contains(".")) {
            extension = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        String contentType = file.getContentType();

        if (!ALLOWED_EXTENSIONS.contains(extension)
                || contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new UnsupportedFileTypeException("Unsupported file format. Allowed formats: JPG, JPEG, PNG");
        }
        return extension;
    }

    private void deleteFileQuietly(String path) {
        if (path == null) {
            return;
        }
        try {
            Path file = Paths.get(path).toAbsolutePath().normalize();
            if (file.startsWith(root)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
        }
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
    }
}
