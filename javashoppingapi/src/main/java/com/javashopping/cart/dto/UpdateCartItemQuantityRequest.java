package com.javashopping.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateCartItemQuantityRequest(
        @NotNull(message = "quantity is required") @Min(value = 1, message = "quantity must be greater than 0") Integer quantity
) {
}
