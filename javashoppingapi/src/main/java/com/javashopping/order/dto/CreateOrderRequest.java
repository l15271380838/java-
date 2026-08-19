package com.javashopping.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull(message = "addressId is required") Long addressId,
        @NotBlank(message = "submitToken is required") String submitToken
) {
}
