package com.javashopping.mq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RabbitMqConfig {

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(MqConstants.ORDER_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderCreatedQueue() {
        return QueueBuilder.durable(MqConstants.ORDER_CREATED_QUEUE).build();
    }

    @Bean
    public Binding orderCreatedBinding(
            @Qualifier("orderExchange") DirectExchange orderExchange,
            @Qualifier("orderCreatedQueue") Queue orderCreatedQueue
    ) {
        return BindingBuilder.bind(orderCreatedQueue)
                .to(orderExchange)
                .with(MqConstants.ORDER_CREATED_ROUTING_KEY);
    }

    @Bean
    public Queue orderCancelDelayQueue(MqProperties mqProperties) {
        return QueueBuilder.durable(MqConstants.ORDER_CANCEL_DELAY_QUEUE)
                .ttl(mqProperties.getOrderCancelDelayMillis())
                .deadLetterExchange(MqConstants.ORDER_EXCHANGE)
                .deadLetterRoutingKey(MqConstants.ORDER_CANCEL_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding orderCancelDelayBinding(
            @Qualifier("orderExchange") DirectExchange orderExchange,
            @Qualifier("orderCancelDelayQueue") Queue orderCancelDelayQueue
    ) {
        return BindingBuilder.bind(orderCancelDelayQueue)
                .to(orderExchange)
                .with(MqConstants.ORDER_CANCEL_DELAY_ROUTING_KEY);
    }

    @Bean
    public Queue orderCancelQueue() {
        return QueueBuilder.durable(MqConstants.ORDER_CANCEL_QUEUE).build();
    }

    @Bean
    public Binding orderCancelBinding(
            @Qualifier("orderExchange") DirectExchange orderExchange,
            @Qualifier("orderCancelQueue") Queue orderCancelQueue
    ) {
        return BindingBuilder.bind(orderCancelQueue)
                .to(orderExchange)
                .with(MqConstants.ORDER_CANCEL_ROUTING_KEY);
    }

    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(MqConstants.PAYMENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue paymentSuccessQueue() {
        return QueueBuilder.durable(MqConstants.PAYMENT_SUCCESS_QUEUE).build();
    }

    @Bean
    public Binding paymentSuccessBinding(
            @Qualifier("paymentExchange") DirectExchange paymentExchange,
            @Qualifier("paymentSuccessQueue") Queue paymentSuccessQueue
    ) {
        return BindingBuilder.bind(paymentSuccessQueue)
                .to(paymentExchange)
                .with(MqConstants.PAYMENT_SUCCESS_ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
