package com.javashopping.product.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateProductStatusRequest(@NotBlank(message = "status is required") String status) {
}
