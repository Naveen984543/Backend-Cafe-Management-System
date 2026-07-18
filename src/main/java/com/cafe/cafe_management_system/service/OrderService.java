package com.cafe.cafe_management_system.service;

import com.cafe.cafe_management_system.dto.OrderRequest;
import com.cafe.cafe_management_system.dto.OrderResponse;
import com.cafe.cafe_management_system.entity.Order;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(String username, OrderRequest request);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getOrdersForUser(String username);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long orderId, Order.OrderStatus newStatus);
}