package com.javashopping.mq.consumer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.mq.config.MqConstants;
import com.javashopping.mq.message.PaymentSuccessMessage;
import com.javashopping.mq.service.MqConsumeLogService;
import com.javashopping.order.entity.OmsOrderItem;
import com.javashopping.order.mapper.OmsOrderItemMapper;
import com.javashopping.product.service.ShopProductDetailCacheService;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentMessageConsumer.class);
    private static final String PAYMENT_SUCCESS_TYPE = "PAYMENT_SUCCESS";
    private static final String PAYMENT_SUCCESS_CONSUMER = "payment-success-consumer";

    private final MqConsumeLogService consumeLogService;
    private final OmsOrderItemMapper orderItemMapper;
    private final ShopProductDetailCacheService shopProductDetailCacheService;

    public PaymentMessageConsumer(
            MqConsumeLogService consumeLogService,
            OmsOrderItemMapper orderItemMapper,
            ShopProductDetailCacheService shopProductDetailCacheService
    ) {
        this.consumeLogService = consumeLogService;
        this.orderItemMapper = orderItemMapper;
        this.shopProductDetailCacheService = shopProductDetailCacheService;
    }

    @RabbitListener(queues = MqConstants.PAYMENT_SUCCESS_QUEUE)
    public void handlePaymentSuccess(PaymentSuccessMessage message) {
        consumeLogService.consumeOnce(
                message.messageId(),
                PAYMENT_SUCCESS_TYPE,
                String.valueOf(message.orderId()),
                PAYMENT_SUCCESS_CONSUMER,
                () -> evictPaidOrderProductCaches(message)
        );
    }

    private void evictPaidOrderProductCaches(PaymentSuccessMessage message) {
        Set<Long> productIds = orderItemMapper.selectList(new LambdaQueryWrapper<OmsOrderItem>()
                        .eq(OmsOrderItem::getOrderId, message.orderId()))
                .stream()
                .map(OmsOrderItem::getProductId)
                .collect(Collectors.toSet());
        productIds.forEach(shopProductDetailCacheService::evict);
        log.info("Handle async payment success task. paymentNo={}, orderId={}, evictedProductCount={}",
                message.paymentNo(), message.orderId(), productIds.size());
    }
}
