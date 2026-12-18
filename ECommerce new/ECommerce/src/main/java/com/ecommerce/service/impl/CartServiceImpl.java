package com.ecommerce.service.impl;

import com.ecommerce.dto.CartItemRequest;
import com.ecommerce.dto.CartItemResponse;
import com.ecommerce.dto.CartItemUpdateRequest;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.dto.ProductResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.interfaces.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public CartResponse getCart() {
        return toResponse(getOrCreateCart());
    }

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCart();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + request.getProductId()));

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        int newQuantity = (existing == null ? 0 : existing.getQuantity()) + request.getQuantity();
        checkStock(product, newQuantity);

        if (existing == null) {
            CartItem item = CartItem.builder().cart(cart).product(product).quantity(newQuantity).build();
            cartItemRepository.save(item);
            cart.getItems().add(item);
        } else {
            existing.setQuantity(newQuantity);
        }
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long itemId, CartItemUpdateRequest request) {
        Cart cart = getOrCreateCart();
        CartItem item = findItem(cart, itemId);
        checkStock(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = getOrCreateCart();
        CartItem item = findItem(cart, itemId);
        cart.getItems().remove(item);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse clearCart() {
        Cart cart = getOrCreateCart();
        cart.getItems().clear();
        return toResponse(cart);
    }

    private Cart getOrCreateCart() {
        User user = currentUser.getUser();
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id " + itemId));
    }

    private void checkStock(Product product, int requested) {
        if (requested > product.getAmount()) {
            throw new InsufficientStockException("Not enough stock for '" + product.getModel()
                    + "': requested " + requested + ", available " + product.getAmount());
        }
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            return CartItemResponse.builder()
                    .id(i.getId())
                    .productId(p.getId())
                    .brand(p.getBrand())
                    .model(p.getModel())
                    .imageUrl(ProductResponse.buildImageUrl(p))
                    .price(p.getPrice())
                    .quantity(i.getQuantity())
                    .subtotal(p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .build();
        }).toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder().id(cart.getId()).items(items).totalPrice(total).build();
    }
}
