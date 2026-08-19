package com.javashopping.mq.service;

import com.javashopping.order.entity.OmsOrder;
import com.javashopping.payment.entity.OmsPayment;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "false")
public class NoopShoppingEventPublisher implements ShoppingEventPublisher {

    @Override
    public void publishOrderCreated(OmsOrder order) {
    }

    @Override
    public void publishPaymentSucceeded(OmsPayment payment) {
    }
}
