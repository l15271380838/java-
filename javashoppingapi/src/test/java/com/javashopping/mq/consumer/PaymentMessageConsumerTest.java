package com.javashopping.mq.consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.mq.message.PaymentSuccessMessage;
import com.javashopping.mq.service.MqConsumeLogService;
import com.javashopping.order.entity.OmsOrderItem;
import com.javashopping.order.mapper.OmsOrderItemMapper;
import com.javashopping.product.service.ShopProductDetailCacheService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentMessageConsumerTest {

    @Mock
    private MqConsumeLogService consumeLogService;

    @Mock
    private OmsOrderItemMapper orderItemMapper;

    @Mock
    private ShopProductDetailCacheService shopProductDetailCacheService;

    @Test
    void shouldEvictPaidOrderProductCachesWhenPaymentSuccessMessageArrives() {
        PaymentMessageConsumer consumer = new PaymentMessageConsumer(
                consumeLogService,
                orderItemMapper,
                shopProductDetailCacheService
        );
        OmsOrderItem firstItem = orderItem(3L);
        OmsOrderItem secondItem = orderItem(5L);
        doAnswer(invocation -> {
            Runnable action = invocation.getArgument(4);
            action.run();
            return true;
        }).when(consumeLogService).consumeOnce(anyString(), anyString(), anyString(), anyString(), any(Runnable.class));
        when(orderItemMapper.selectList(any())).thenReturn(List.of(firstItem, secondItem));

        consumer.handlePaymentSuccess(new PaymentSuccessMessage(
                "payment-success-9",
                9L,
                "PAY-001",
                88L,
                "ORD-001",
                100L
        ));

        verify(shopProductDetailCacheService).evict(3L);
        verify(shopProductDetailCacheService).evict(5L);
    }

    private OmsOrderItem orderItem(Long productId) {
        OmsOrderItem item = new OmsOrderItem();
        item.setOrderId(88L);
        item.setProductId(productId);
        return item;
    }
}
