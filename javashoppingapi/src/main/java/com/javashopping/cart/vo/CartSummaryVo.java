package com.javashopping.cart.vo;

import java.math.BigDecimal;

public record CartSummaryVo(
        int totalQuantity,
        int checkedQuantity,
        BigDecimal totalAmount,
        BigDecimal checkedAmount
) {
}
