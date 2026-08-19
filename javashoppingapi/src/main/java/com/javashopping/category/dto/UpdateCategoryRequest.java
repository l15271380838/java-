package com.javashopping.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
        @NotBlank(message = "name is required") @Size(max = 64) String name,
        Integer sort
) {
}
