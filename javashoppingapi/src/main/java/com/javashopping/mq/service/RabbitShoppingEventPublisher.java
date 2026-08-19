package com.javashopping.mq.service;

import com.javashopping.mq.config.MqConstants;
import com.javashopping.mq.message.OrderCancelMessage;
import com.javashopping.mq.message.OrderCreatedMessage;
import com.javashopping.mq.message.PaymentSuccessMessage;
import com.javashopping.order.entity.OmsOrder;
import com.javashopping.payment.entity.OmsPayment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RabbitShoppingEventPublisher implements ShoppingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitShoppingEventPublisher.class);
    private static final String AUTO_CANCEL_REASON = "AUTO_CANCEL_UNPAID";

    private final RabbitTemplate rabbitTemplate;

    public RabbitShoppingEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishOrderCreated(OmsOrder order) {
        OrderCreatedMessage createdMessage = OrderCreatedMessage.from(order);
        OrderCancelMessage cancelMessage = OrderCancelMessage.from(order, AUTO_CANCEL_REASON);
        publishAfterCommit(() -> {
            send(MqConstants.ORDER_EXCHANGE, MqConstants.ORDER_CREATED_ROUTING_KEY,
                    createdMessage.messageId(), createdMessage);
            send(MqConstants.ORDER_EXCHANGE, MqConstants.ORDER_CANCEL_DELAY_ROUTING_KEY,
                    cancelMessage.messageId(), cancelMessage);
            log.info("Publish order MQ messages. orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        });
    }

    @Override
    public void publishPaymentSucceeded(OmsPayment payment) {
        PaymentSuccessMessage message = PaymentSuccessMessage.from(payment);
        publishAfterCommit(() -> {
            send(MqConstants.PAYMENT_EXCHANGE, MqConstants.PAYMENT_SUCCESS_ROUTING_KEY,
                    message.messageId(), message);
            log.info("Publish payment success MQ message. paymentNo={}, orderId={}",
                    payment.getPaymentNo(), payment.getOrderId());
        });
    }

    private void send(String exchange, String routingKey, String messageId, Object payload) {
        MessagePostProcessor postProcessor = message -> {
            message.getMessageProperties().setMessageId(messageId);
            return message;
        };
        rabbitTemplate.convertAndSend(exchange, routingKey, payload, postProcessor);
    }

    private void publishAfterCommit(Runnable task) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            task.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                task.run();
            }
        });
    }
}
