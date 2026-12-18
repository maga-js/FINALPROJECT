package com.ecommerce.service.interfaces;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    List<OrderResponse> getMyOrders();

    OrderResponse getById(Long id);

    List<OrderResponse> getAllOrders();

    OrderResponse updateStatus(Long id, OrderStatus status);
}
