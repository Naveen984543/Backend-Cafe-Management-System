package com.cafe.cafe_management_system.serviceImpl;

import com.cafe.cafe_management_system.dto.*;
import com.cafe.cafe_management_system.entity.MenuItem;
import com.cafe.cafe_management_system.entity.Order;
import com.cafe.cafe_management_system.entity.OrderItem;
import com.cafe.cafe_management_system.entity.User;
import com.cafe.cafe_management_system.exception.InsufficientStockException;
import com.cafe.cafe_management_system.exception.ResourceNotFoundException;
import com.cafe.cafe_management_system.repository.MenuItemRepository;
import com.cafe.cafe_management_system.repository.OrderRepository;
import com.cafe.cafe_management_system.repository.UserRepository;
import com.cafe.cafe_management_system.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, MenuItemRepository menuItemRepository,
                             UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public OrderResponse placeOrder(String username, OrderRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Order order = new Order();
        order.setUser(user);
        order.setTableNumber(request.getTableNumber());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setOrderTime(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found with id: " + itemReq.getMenuItemId()));

            if (!menuItem.isAvailable() || menuItem.getQuantityAvailable() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for '" + menuItem.getName() + "'. Available: "
                                + menuItem.getQuantityAvailable() + ", requested: " + itemReq.getQuantity());
            }

            // Deduct stock immediately so two customers can't over-order the same item
            menuItem.setQuantityAvailable(menuItem.getQuantityAvailable() - itemReq.getQuantity());
            menuItemRepository.save(menuItem);

            OrderItem orderItem = new OrderItem(menuItem, itemReq.getQuantity(), menuItem.getPrice());
            order.addOrderItem(orderItem);

            total = total.add(orderItem.getSubtotal());
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        return toResponse(saved);
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        return toResponse(findOrderOrThrow(orderId));
    }

    @Override
    public List<OrderResponse> getOrdersForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        return orderRepository.findByUserOrderByOrderTimeDesc(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByOrderTimeDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = findOrderOrThrow(orderId);
        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(oi -> new OrderItemResponse(
                        oi.getMenuItem().getId(),
                        oi.getMenuItem().getName(),
                        oi.getQuantity(),
                        oi.getUnitPrice(),
                        oi.getSubtotal()
                ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getId(),
                order.getUser().getUsername(),
                order.getTableNumber(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getOrderTime()
        );
    }
}