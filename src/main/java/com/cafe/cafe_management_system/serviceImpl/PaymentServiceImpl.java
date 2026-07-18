package com.cafe.cafe_management_system.serviceImpl;

import com.cafe.cafe_management_system.dto.PaymentRequest;
import com.cafe.cafe_management_system.dto.PaymentResponse;
import com.cafe.cafe_management_system.entity.Order;
import com.cafe.cafe_management_system.entity.Payment;
import com.cafe.cafe_management_system.exception.ResourceNotFoundException;
import com.cafe.cafe_management_system.repository.OrderRepository;
import com.cafe.cafe_management_system.repository.PaymentRepository;
import com.cafe.cafe_management_system.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + request.getOrderId()));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setMethod(request.getPaymentMethod());
        // Mock gateway: always succeeds. Replace with a real provider call and
        // set status based on its response.
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        payment.setPaymentTime(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);

        // Move the order forward once payment succeeds
        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentForOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for order id: " + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getMethod().name(),
                payment.getStatus().name(),
                payment.getTransactionId(),
                payment.getPaymentTime()
        );
    }
}