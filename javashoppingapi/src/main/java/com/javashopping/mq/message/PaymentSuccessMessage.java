package com.javashopping.mq.message;

import com.javashopping.payment.entity.OmsPayment;

public record PaymentSuccessMessage(
        String messageId,
        Long paymentId,
        String paymentNo,
        Long orderId,
        String orderNo,
        Long userId
) {

    public static PaymentSuccessMessage from(OmsPayment payment) {
        return new PaymentSuccessMessage(
                "payment-success-" + payment.getId(),
                payment.getId(),
                payment.getPaymentNo(),
                payment.getOrderId(),
                payment.getOrderNo(),
                payment.getUserId()
        );
    }
}
