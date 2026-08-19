package com.javashopping.mq.message;

import com.javashopping.order.entity.OmsOrder;

public record OrderCancelMessage(
        String messageId,
        Long orderId,
        String orderNo,
        Long userId,
        String reason
) {

    public static OrderCancelMessage from(OmsOrder order, String reason) {
        return new OrderCancelMessage(
                "order-cancel-" + order.getId(),
                order.getId(),
                order.getOrderNo(),
                order.getUserId(),
                reason
        );
    }
}
