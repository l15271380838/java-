package com.javashopping.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentCallbackRequest(
        @NotBlank(message = "paymentNo is required") @Size(max = 64) String paymentNo,
        @NotNull(message = "success is required") Boolean success,
        @Size(max = 64) String tradeNo,
        @Size(max = 255) String failureReason
) {
}
