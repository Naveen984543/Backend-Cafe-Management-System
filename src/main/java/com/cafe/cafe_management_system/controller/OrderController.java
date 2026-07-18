package com.cafe.cafe_management_system.controller;

import com.cafe.cafe_management_system.dto.OrderRequest;
import com.cafe.cafe_management_system.dto.OrderResponse;
import com.cafe.cafe_management_system.dto.OrderStatusUpdateRequest;
import com.cafe.cafe_management_system.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Any authenticated user (typically CUSTOMER) places their own order
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request,
                                                      Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(orderService.placeOrder(username, request));
    }

    // Logged-in customer viewing their own order history
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(orderService.getOrdersForUser(username));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // Waiter/Admin dashboard - all orders across all customers/tables
    // Locked to WAITER/ADMIN via "/api/waiter/**" style matcher - see note below
    @GetMapping("/all")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // Waiter/Admin updates order progress: PENDING -> CONFIRMED -> PREPARING -> READY -> DELIVERED
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                       @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.getStatus()));
    }
}