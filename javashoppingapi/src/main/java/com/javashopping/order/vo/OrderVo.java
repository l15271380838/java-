package com.javashopping.order.vo;

import java.time.LocalDateTime;
import java.util.List;

public record OrderVo(
        Long orderId,
        String orderNo,
        String status,
        OrderAddressSnapshotVo address,
        List<OrderItemVo> items,
        OrderSummaryVo summary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime cancelledAt,
        String cancelledReason
) {
}
