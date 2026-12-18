package com.ecommerce.service.impl;

import com.ecommerce.dto.PageResponse;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.CategoryNotFoundException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.filter.ProductFilter;
import com.ecommerce.filter.ProductSpecification;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.interfaces.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartItemRepository cartItemRepository;
    private final CurrentUser currentUser;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.getCategoryId());

        Product product = Product.builder()
                .brand(request.getBrand())
                .model(request.getModel())
                .description(request.getDescription())
                .price(request.getPrice())
                .amount(request.getAmount())
                .rating(request.getRating() == null ? 0 : request.getRating())
                .category(category)
                .seller(currentUser.getUser())
                .build();

        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        currentUser.assertCanManage(product);

        product.setBrand(request.getBrand());
        product.setModel(request.getModel());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setAmount(request.getAmount());
        if (request.getRating() != null) {
            product.setRating(request.getRating());
        }
        product.setCategory(findCategory(request.getCategoryId()));

        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findProduct(id);
        currentUser.assertCanManage(product);

        String imagePath = product.getImageUrl();
        cartItemRepository.deleteByProductId(id);
        productRepository.delete(product);
        productRepository.flush();

        if (imagePath != null) {
            try {
                Path file = Paths.get(imagePath).toAbsolutePath().normalize();
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getMyProducts() {
        return productRepository.findBySellerId(currentUser.getUser().getId())
                .stream().map(ProductResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> filter(ProductFilter filter, String sortBy, String direction,
                                                int page, int size) {
        Pageable pageable = buildPageable(sortBy, direction, page, size);
        Page<ProductResponse> result = productRepository
                .findAll(ProductSpecification.withFilter(filter), pageable)
                .map(ProductResponse::from);
        return PageResponse.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> sortByPrice(boolean ascending, int page, int size) {
        return filter(new ProductFilter(), "price", ascending ? "asc" : "desc", page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> sortByRating(boolean ascending, int page, int size) {
        return filter(new ProductFilter(), "rating", ascending ? "asc" : "desc", page, size);
    }

    private Pageable buildPageable(String sortBy, String direction, int page, int size) {
        int pageNumber = Math.max(page, 0);
        int pageSize = size < 1 ? 10 : Math.min(size, 100);

        Sort sort = Sort.unsorted();
        if (sortBy != null && !sortBy.isBlank()) {
            String field;
            switch (sortBy.toLowerCase()) {
                case "price" -> field = "price";
                case "rating" -> field = "rating";
                default -> throw new BadRequestException("sortBy must be 'price' or 'rating'");
            }
            Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(dir, field);
        }
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id " + id));
    }
}
