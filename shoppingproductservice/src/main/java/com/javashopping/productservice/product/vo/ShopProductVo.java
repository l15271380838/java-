package com.javashopping.productservice.product.vo;

import java.math.BigDecimal;

public record ShopProductVo(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String productSn,
        BigDecimal price,
        Integer stock,
        String description
) {
}
