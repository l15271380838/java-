package com.javashopping.order.vo;

import java.math.BigDecimal;

public record OrderItemVo(
        Long id,
        Long productId,
        Long categoryId,
        String productName,
        String productSn,
        String categoryName,
        BigDecimal productPrice,
        Integer quantity,
        BigDecimal subtotalAmount
) {
}
