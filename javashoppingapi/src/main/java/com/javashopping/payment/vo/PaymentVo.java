package com.javashopping.payment.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentVo(
        Long id,
        String paymentNo,
        Long orderId,
        String orderNo,
        BigDecimal amount,
        String channel,
        String status,
        Boolean inventoryDeducted,
        String callbackTradeNo,
        LocalDateTime paidAt,
        LocalDateTime failedAt,
        String failureReason,
        LocalDateTime closedAt,
        String closedReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
