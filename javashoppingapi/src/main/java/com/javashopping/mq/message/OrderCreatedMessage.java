package com.javashopping.mq.message;

import com.javashopping.order.entity.OmsOrder;

public record OrderCreatedMessage(
        String messageId,
        Long orderId,
        String orderNo,
        Long userId
) {

    public static OrderCreatedMessage from(OmsOrder order) {
        return new OrderCreatedMessage(
                "order-created-" + order.getId(),
                order.getId(),
                order.getOrderNo(),
                order.getUserId()
        );
    }
}
