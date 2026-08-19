package com.javashopping.cart.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateCartItemCheckedRequest(@NotNull(message = "checked is required") Boolean checked) {
}
