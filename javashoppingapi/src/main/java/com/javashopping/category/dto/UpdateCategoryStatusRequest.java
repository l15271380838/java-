package com.javashopping.category.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateCategoryStatusRequest(@NotBlank(message = "status is required") String status) {
}
