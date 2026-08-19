package com.javashopping.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.mq.service.ShoppingEventPublisher;
import com.javashopping.order.entity.OmsOrder;
import com.javashopping.order.entity.OmsOrderItem;
import com.javashopping.order.mapper.OmsOrderItemMapper;
import com.javashopping.order.mapper.OmsOrderMapper;
import com.javashopping.payment.dto.CreatePaymentRequest;
import com.javashopping.payment.dto.PaymentCallbackRequest;
import com.javashopping.payment.entity.OmsPayment;
import com.javashopping.payment.mapper.OmsPaymentMapper;
import com.javashopping.payment.vo.PaymentVo;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private OmsPaymentMapper paymentMapper;

    @Mock
    private OmsOrderMapper orderMapper;

    @Mock
    private OmsOrderItemMapper orderItemMapper;

    @Mock
    private PmsProductMapper productMapper;

    @Mock
    private ShoppingEventPublisher shoppingEventPublisher;

    @Test
    void shouldRejectPaymentCreationWhenStockIsNotEnough() {
        initializeTableInfo();
        PaymentService paymentService = new PaymentService(
                paymentMapper,
                orderMapper,
                orderItemMapper,
                productMapper,
                shoppingEventPublisher
        );
        OmsOrder order = pendingOrder();
        OmsOrderItem orderItem = orderItem(3L, 2);

        when(orderMapper.selectOne(any())).thenReturn(order);
        when(paymentMapper.selectList(any())).thenReturn(List.of());
        when(paymentMapper.insert(any(OmsPayment.class))).thenAnswer(invocation -> {
            OmsPayment payment = invocation.getArgument(0);
            payment.setId(10L);
            return 1;
        });
        when(orderItemMapper.selectList(any())).thenReturn(List.of(orderItem));
        when(productMapper.deductStock(3L, 2)).thenReturn(0);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> paymentService.create(new CreatePaymentRequest(88L, "mock"))
            );

            assertEquals(ErrorCode.STOCK_NOT_ENOUGH, exception.getErrorCode());
            verify(paymentMapper, never()).updateById(any(OmsPayment.class));
        }
    }

    @Test
    void shouldIgnoreDuplicatedSuccessCallback() {
        initializeTableInfo();
        PaymentService paymentService = new PaymentService(
                paymentMapper,
                orderMapper,
                orderItemMapper,
                productMapper,
                shoppingEventPublisher
        );
        OmsPayment payment = payment("SUCCESS", 1);
        when(paymentMapper.selectOne(any())).thenReturn(payment);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            PaymentVo result = paymentService.callback(new PaymentCallbackRequest("PAY-001", true, "T-1", null));

            assertEquals("SUCCESS", result.status());
            verify(orderMapper, never()).update(any(), any());
            verify(productMapper, never()).rollbackStock(any(), any());
            verify(shoppingEventPublisher, never()).publishPaymentSucceeded(any());
        }
    }

    @Test
    void shouldRollbackInventoryWhenCallbackFailed() {
        initializeTableInfo();
        PaymentService paymentService = new PaymentService(
                paymentMapper,
                orderMapper,
                orderItemMapper,
                productMapper,
                shoppingEventPublisher
        );
        OmsPayment payment = payment("PENDING", 1);
        OmsPayment failedPayment = payment("FAILED", 0);
        OmsOrderItem orderItem = orderItem(3L, 2);

        when(paymentMapper.selectOne(any())).thenReturn(payment);
        when(paymentMapper.update(any(), any())).thenReturn(1);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(orderItem));
        when(productMapper.rollbackStock(3L, 2)).thenReturn(1);
        when(orderMapper.update(any(), any())).thenReturn(1);
        when(paymentMapper.selectById(9L)).thenReturn(failedPayment);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            PaymentVo result = paymentService.callback(new PaymentCallbackRequest("PAY-001", false, "T-1", "fail"));

            assertEquals("FAILED", result.status());
            verify(productMapper).rollbackStock(3L, 2);
            verify(orderMapper).update(any(), any());
        }
    }

    @Test
    void shouldPublishPaymentSuccessMessageAfterSuccessfulCallback() {
        initializeTableInfo();
        PaymentService paymentService = new PaymentService(
                paymentMapper,
                orderMapper,
                orderItemMapper,
                productMapper,
                shoppingEventPublisher
        );
        OmsPayment payment = payment("PENDING", 1);
        OmsPayment successPayment = payment("SUCCESS", 1);
        OmsOrder order = pendingOrder();

        when(paymentMapper.selectOne(any())).thenReturn(payment);
        when(orderMapper.selectById(88L)).thenReturn(order);
        when(paymentMapper.update(any(), any())).thenReturn(1);
        when(orderMapper.update(any(), any())).thenReturn(1);
        when(paymentMapper.selectById(9L)).thenReturn(successPayment);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            PaymentVo result = paymentService.callback(new PaymentCallbackRequest("PAY-001", true, "T-1", null));

            assertEquals("SUCCESS", result.status());
            verify(shoppingEventPublisher).publishPaymentSucceeded(payment);
        }
    }

    private OmsOrder pendingOrder() {
        OmsOrder order = new OmsOrder();
        order.setId(88L);
        order.setOrderNo("ORD-001");
        order.setUserId(100L);
        order.setStatus("PENDING_PAYMENT");
        order.setPayAmount(new BigDecimal("20.00"));
        return order;
    }

    private OmsOrderItem orderItem(Long productId, Integer quantity) {
        OmsOrderItem item = new OmsOrderItem();
        item.setOrderId(88L);
        item.setProductId(productId);
        item.setQuantity(quantity);
        return item;
    }

    private OmsPayment payment(String status, Integer inventoryDeducted) {
        OmsPayment payment = new OmsPayment();
        payment.setId(9L);
        payment.setPaymentNo("PAY-001");
        payment.setOrderId(88L);
        payment.setOrderNo("ORD-001");
        payment.setUserId(100L);
        payment.setAmount(new BigDecimal("20.00"));
        payment.setChannel("MOCK");
        payment.setStatus(status);
        payment.setInventoryDeducted(inventoryDeducted);
        return payment;
    }

    private void initializeTableInfo() {
        Configuration configuration = new Configuration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, OmsPayment.class);
        TableInfoHelper.initTableInfo(assistant, OmsOrder.class);
        TableInfoHelper.initTableInfo(assistant, OmsOrderItem.class);
        TableInfoHelper.initTableInfo(assistant, PmsProduct.class);
    }
}
