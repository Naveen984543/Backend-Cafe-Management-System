package com.cafe.cafe_management_system.dto;

import jakarta.validation.constraints.NotNull;
import com.cafe.cafe_management_system.entity.Order;

public class OrderStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private Order.OrderStatus status;

    public Order.OrderStatus getStatus() { return status; }
    public void setStatus(Order.OrderStatus status) { this.status = status; }
}