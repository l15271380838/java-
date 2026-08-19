package com.javashopping.product.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductVo(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String productSn,
        BigDecimal price,
        Integer stock,
        String description,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
