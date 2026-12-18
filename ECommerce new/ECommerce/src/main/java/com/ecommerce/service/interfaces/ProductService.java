package com.ecommerce.service.interfaces;

import com.ecommerce.dto.PageResponse;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.filter.ProductFilter;

import java.util.List;

public interface ProductService {

    List<ProductResponse> getAll();

    ProductResponse getById(Long id);

    ProductResponse create(ProductRequest request);

    ProductResponse update(Long id, ProductRequest request);

    void delete(Long id);

    List<ProductResponse> getMyProducts();

    PageResponse<ProductResponse> filter(ProductFilter filter, String sortBy, String direction, int page, int size);

    PageResponse<ProductResponse> sortByPrice(boolean ascending, int page, int size);

    PageResponse<ProductResponse> sortByRating(boolean ascending, int page, int size);
}
