package com.javashopping.mq.service;

import com.javashopping.order.entity.OmsOrder;
import com.javashopping.payment.entity.OmsPayment;

public interface ShoppingEventPublisher {

    void publishOrderCreated(OmsOrder order);

    void publishPaymentSucceeded(OmsPayment payment);
}
