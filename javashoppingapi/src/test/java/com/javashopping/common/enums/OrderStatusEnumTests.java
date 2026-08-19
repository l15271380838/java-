package com.javashopping.common.enums;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OrderStatusEnumTests {

    @Test
    void pendingPaymentCanCancelAndTransferToPaidOrCancelled() {
        assertTrue(OrderStatusEnum.PENDING_PAYMENT.canCancel());
        assertTrue(OrderStatusEnum.PENDING_PAYMENT.canTransferTo(OrderStatusEnum.CANCELLED));
        assertTrue(OrderStatusEnum.PENDING_PAYMENT.canTransferTo(OrderStatusEnum.PAID));
    }

    @Test
    void terminalStatesCannotCancelOrTransfer() {
        assertFalse(OrderStatusEnum.CANCELLED.canCancel());
        assertFalse(OrderStatusEnum.CANCELLED.canTransferTo(OrderStatusEnum.PENDING_PAYMENT));
        assertFalse(OrderStatusEnum.PAID.canCancel());
        assertFalse(OrderStatusEnum.PAID.canTransferTo(OrderStatusEnum.CANCELLED));
    }
}
