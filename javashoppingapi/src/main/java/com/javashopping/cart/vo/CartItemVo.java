package com.javashopping.cart.vo;

import java.math.BigDecimal;

public record CartItemVo(
        Long id,
        Long productId,
        Long categoryId,
        String productName,
        String productSn,
        String categoryName,
        BigDecimal price,
        Integer quantity,
        boolean checked,
        String productStatus,
        String categoryStatus,
        boolean available,
        String invalidReason,
        BigDecimal subtotalAmount
) {
}
