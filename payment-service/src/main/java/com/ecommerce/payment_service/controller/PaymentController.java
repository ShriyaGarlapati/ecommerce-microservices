package com.ecommerce.payment_service.controller;


import com.ecommerce.payment_service.dto.PaymentRequest;
import com.ecommerce.payment_service.dto.PaymentResponse;
import com.ecommerce.payment_service.dto.RefundRequest;
import com.ecommerce.payment_service.dto.RefundResponse;
import com.ecommerce.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<PaymentResponse> getByOrderId(
            @PathVariable("orderId") Long orderId) {
        PaymentResponse response = paymentService.getByOrderId(orderId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{paymentId}/refunds")
    public ResponseEntity<RefundResponse> createRefund(
            @PathVariable("paymentId") Long paymentId,
            @Valid @RequestBody RefundRequest request) {
        RefundResponse response = paymentService.createRefund(paymentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{paymentId}/refunds")
    public ResponseEntity<List<RefundResponse>> getRefunds(
            @PathVariable("paymentId") Long paymentId) {
        List<RefundResponse> responses = paymentService.getRefunds(paymentId);
        return ResponseEntity.ok(responses);
    }
}

