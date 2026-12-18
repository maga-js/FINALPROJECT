package com.ecommerce.service.interfaces;

import com.ecommerce.dto.CartItemRequest;
import com.ecommerce.dto.CartItemUpdateRequest;
import com.ecommerce.dto.CartResponse;

public interface CartService {

    CartResponse getCart();

    CartResponse addItem(CartItemRequest request);

    CartResponse updateItem(Long itemId, CartItemUpdateRequest request);

    CartResponse removeItem(Long itemId);

    CartResponse clearCart();
}
