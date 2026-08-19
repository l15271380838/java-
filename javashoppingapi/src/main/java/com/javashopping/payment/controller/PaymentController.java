package com.javashopping.payment.controller;

import com.javashopping.common.api.ApiResponse;
import com.javashopping.payment.dto.CreatePaymentRequest;
import com.javashopping.payment.dto.PaymentCallbackRequest;
import com.javashopping.payment.service.PaymentService;
import com.javashopping.payment.vo.PaymentVo;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ApiResponse<PaymentVo> create(@Valid @RequestBody CreatePaymentRequest request) {
        return ApiResponse.success(paymentService.create(request));
    }

    @PostMapping("/callback")
    public ApiResponse<PaymentVo> callback(@Valid @RequestBody PaymentCallbackRequest request) {
        return ApiResponse.success(paymentService.callback(request));
    }
}
