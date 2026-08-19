package com.javashopping.mq.consumer;

import com.javashopping.mq.config.MqConstants;
import com.javashopping.mq.message.OrderCancelMessage;
import com.javashopping.mq.message.OrderCreatedMessage;
import com.javashopping.mq.service.MqConsumeLogService;
import com.javashopping.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OrderMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderMessageConsumer.class);
    private static final String ORDER_CREATED_TYPE = "ORDER_CREATED";
    private static final String ORDER_CANCEL_TYPE = "ORDER_CANCEL";
    private static final String ORDER_CREATED_CONSUMER = "order-created-consumer";
    private static final String ORDER_CANCEL_CONSUMER = "order-cancel-consumer";

    private final MqConsumeLogService consumeLogService;
    private final OrderService orderService;

    public OrderMessageConsumer(MqConsumeLogService consumeLogService, OrderService orderService) {
        this.consumeLogService = consumeLogService;
        this.orderService = orderService;
    }

    @RabbitListener(queues = MqConstants.ORDER_CREATED_QUEUE)
    public void handleOrderCreated(OrderCreatedMessage message) {
        consumeLogService.consumeOnce(
                message.messageId(),
                ORDER_CREATED_TYPE,
                String.valueOf(message.orderId()),
                ORDER_CREATED_CONSUMER,
                () -> log.info("Handle async order created task. orderId={}, orderNo={}, userId={}",
                        message.orderId(), message.orderNo(), message.userId())
        );
    }

    @RabbitListener(queues = MqConstants.ORDER_CANCEL_QUEUE)
    public void handleOrderCancel(OrderCancelMessage message) {
        consumeLogService.consumeOnce(
                message.messageId(),
                ORDER_CANCEL_TYPE,
                String.valueOf(message.orderId()),
                ORDER_CANCEL_CONSUMER,
                () -> orderService.autoCancelUnpaidOrder(message.orderId(), message.reason())
        );
    }
}
