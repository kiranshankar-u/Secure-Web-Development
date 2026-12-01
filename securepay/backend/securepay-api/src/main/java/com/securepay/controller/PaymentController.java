package com.securepay.controller;

import com.securepay.dto.request.PaymentRequest;
import com.securepay.dto.response.PaymentResponse;
import com.securepay.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController{
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService){
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> pay(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @Valid @RequestBody PaymentRequest request){
        PaymentResponse response = paymentService.pay(authentication.getName(), idempotencyKey, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}