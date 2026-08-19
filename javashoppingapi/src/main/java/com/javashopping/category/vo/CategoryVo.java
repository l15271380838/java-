package com.javashopping.category.vo;

import java.time.LocalDateTime;

public record CategoryVo(
        Long id,
        String name,
        String status,
        Integer sort,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
