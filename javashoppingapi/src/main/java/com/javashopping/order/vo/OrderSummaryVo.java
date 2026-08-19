package com.javashopping.order.vo;

import java.math.BigDecimal;

public record OrderSummaryVo(
        int itemCount,
        int totalQuantity,
        BigDecimal totalAmount,
        BigDecimal payAmount
) {
}
