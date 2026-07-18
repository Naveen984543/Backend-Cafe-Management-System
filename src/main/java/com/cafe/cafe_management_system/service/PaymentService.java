package com.cafe.cafe_management_system.service;

import com.cafe.cafe_management_system.dto.PaymentRequest;
import com.cafe.cafe_management_system.dto.PaymentResponse;

public interface PaymentService {

    /**
     * Processes payment for an order. This is a MOCK gateway - it always
     * succeeds and generates a fake transaction id. Swap this out for a real
     * provider (Razorpay/Stripe/etc.) integration later.
     */
    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentForOrder(Long orderId);
}