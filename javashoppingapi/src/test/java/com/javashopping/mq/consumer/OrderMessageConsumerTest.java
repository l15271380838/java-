package com.javashopping.mq.consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

import com.javashopping.mq.message.OrderCancelMessage;
import com.javashopping.mq.service.MqConsumeLogService;
import com.javashopping.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderMessageConsumerTest {

    @Mock
    private MqConsumeLogService consumeLogService;

    @Mock
    private OrderService orderService;

    @Test
    void shouldAutoCancelUnpaidOrderWhenCancelMessageArrives() {
        OrderMessageConsumer consumer = new OrderMessageConsumer(consumeLogService, orderService);
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(4);
            action.run();
            return true;
        }).when(consumeLogService).consumeOnce(anyString(), anyString(), anyString(), anyString(), any(Runnable.class));

        consumer.handleOrderCancel(new OrderCancelMessage(
                "order-cancel-88",
                88L,
                "ORD-001",
                100L,
                "AUTO_CANCEL_UNPAID"
        ));

        verify(orderService).autoCancelUnpaidOrder(88L, "AUTO_CANCEL_UNPAID");
    }
}
