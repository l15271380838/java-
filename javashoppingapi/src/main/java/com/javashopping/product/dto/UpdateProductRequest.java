package com.javashopping.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotNull(message = "categoryId is required") Long categoryId,
        @NotBlank(message = "name is required") @Size(max = 128) String name,
        @NotBlank(message = "productSn is required") @Size(max = 64) String productSn,
        @NotNull(message = "price is required") @DecimalMin(value = "0.01", message = "price must be greater than 0") BigDecimal price,
        @NotNull(message = "stock is required") @Min(value = 0, message = "stock must be greater than or equal to 0") Integer stock,
        @Size(max = 500) String description,
        @NotBlank(message = "status is required") String status
) {
}
