package com.javashopping.mq.config;

public final class MqConstants {

    public static final String ORDER_EXCHANGE = "javashopping.order.exchange";
    public static final String ORDER_CREATED_QUEUE = "javashopping.order.created.queue";
    public static final String ORDER_CANCEL_DELAY_QUEUE = "javashopping.order.cancel.delay.queue";
    public static final String ORDER_CANCEL_QUEUE = "javashopping.order.cancel.queue";
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    public static final String ORDER_CANCEL_DELAY_ROUTING_KEY = "order.cancel.delay";
    public static final String ORDER_CANCEL_ROUTING_KEY = "order.cancel";

    public static final String PAYMENT_EXCHANGE = "javashopping.payment.exchange";
    public static final String PAYMENT_SUCCESS_QUEUE = "javashopping.payment.success.queue";
    public static final String PAYMENT_SUCCESS_ROUTING_KEY = "payment.success";

    private MqConstants() {
    }
}
