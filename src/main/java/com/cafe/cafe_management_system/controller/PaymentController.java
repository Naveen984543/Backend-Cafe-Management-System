package com.cafe.cafe_management_system.controller;

import com.cafe.cafe_management_system.dto.PaymentRequest;
import com.cafe.cafe_management_system.dto.PaymentResponse;
import com.cafe.cafe_management_system.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Customer pays for their order after placing it
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.processPayment(request));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentForOrder(orderId));
    }
}