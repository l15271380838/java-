package com.javashopping.order.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.javashopping.address.service.AddressService;
import com.javashopping.address.vo.AddressVo;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.cart.entity.OmsCartItem;
import com.javashopping.cart.mapper.OmsCartItemMapper;
import com.javashopping.cart.service.CheckedCartService;
import com.javashopping.cart.service.CheckedCartSnapshot;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartSummaryVo;
import com.javashopping.mq.service.ShoppingEventPublisher;
import com.javashopping.order.dto.CreateOrderRequest;
import com.javashopping.order.entity.OmsOrder;
import com.javashopping.order.entity.OmsOrderItem;
import com.javashopping.order.entity.OmsOrderSubmitToken;
import com.javashopping.order.mapper.OmsOrderItemMapper;
import com.javashopping.order.mapper.OmsOrderMapper;
import com.javashopping.order.mapper.OmsOrderSubmitTokenMapper;
import com.javashopping.payment.service.PaymentService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
class OrderServiceTest {

    @Mock
    private OmsOrderMapper orderMapper;

    @Mock
    private OmsOrderItemMapper orderItemMapper;

    @Mock
    private OmsOrderSubmitTokenMapper submitTokenMapper;

    @Mock
    private OmsCartItemMapper cartItemMapper;

    @Mock
    private CheckedCartService checkedCartService;

    @Mock
    private AddressService addressService;

    @Mock
    private PaymentService paymentService;

    @Mock
    private ShoppingEventPublisher shoppingEventPublisher;

    @Test
    void shouldHardDeleteCheckedCartItemsAfterOrderCreation() {
        initializeTableInfo();

        OrderService orderService = new OrderService(
                orderMapper,
                orderItemMapper,
                submitTokenMapper,
                cartItemMapper,
                checkedCartService,
                addressService,
                paymentService,
                shoppingEventPublisher
        );

        AddressVo address = new AddressVo(
                8L,
                "张三",
                "13800000000",
                "上海市",
                "上海市",
                "浦东新区",
                "世纪大道 1 号",
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        OmsOrderSubmitToken submitToken = new OmsOrderSubmitToken();
        submitToken.setId(7L);
        submitToken.setUserId(100L);
        submitToken.setSubmitToken("token-1");
        submitToken.setConsumed(0);

        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setId(11L);
        cartItem.setUserId(100L);
        cartItem.setProductId(3L);
        cartItem.setQuantity(1);
        cartItem.setChecked(1);

        CartItemVo itemVo = new CartItemVo(
                11L,
                3L,
                9L,
                "iPhone",
                "SKU-001",
                "手机",
                new BigDecimal("6999.00"),
                1,
                true,
                "ON_SALE",
                "ENABLE",
                true,
                null,
                new BigDecimal("6999.00")
        );
        CheckedCartSnapshot snapshot = new CheckedCartSnapshot(
                List.of(cartItem),
                List.of(itemVo),
                new CartSummaryVo(1, 1, new BigDecimal("6999.00"), new BigDecimal("6999.00"))
        );

        when(addressService.getById(8L)).thenReturn(address);
        when(submitTokenMapper.selectOne(any())).thenReturn(submitToken);
        when(submitTokenMapper.update(any(), any())).thenReturn(1);
        when(checkedCartService.getCheckedSnapshotForCurrentUser()).thenReturn(snapshot);
        when(orderMapper.insert(any(OmsOrder.class))).thenAnswer(invocation -> {
            OmsOrder order = invocation.getArgument(0);
            order.setId(88L);
            return 1;
        });
        when(orderItemMapper.insert(any(OmsOrderItem.class))).thenReturn(1);
        when(submitTokenMapper.updateById(any(OmsOrderSubmitToken.class))).thenReturn(1);
        when(submitTokenMapper.delete(any())).thenReturn(1);
        when(orderMapper.selectOne(any())).thenAnswer(invocation -> {
            OmsOrder order = new OmsOrder();
            order.setId(88L);
            order.setOrderNo("ORD-001");
            order.setUserId(100L);
            order.setStatus("PENDING_PAYMENT");
            order.setReceiverName(address.receiverName());
            order.setReceiverPhone(address.receiverPhone());
            order.setReceiverProvince(address.province());
            order.setReceiverCity(address.city());
            order.setReceiverDistrict(address.district());
            order.setReceiverDetailAddress(address.detailAddress());
            order.setItemCount(1);
            order.setTotalQuantity(1);
            order.setTotalAmount(new BigDecimal("6999.00"));
            order.setPayAmount(new BigDecimal("6999.00"));
            return order;
        });
        when(orderItemMapper.selectList(any())).thenReturn(List.of());

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            orderService.create(new CreateOrderRequest(8L, "token-1"));

            verify(cartItemMapper).hardDeleteBatchIds(List.of(11L));
            verify(cartItemMapper, never()).deleteBatchIds(List.of(11L));
            verify(shoppingEventPublisher).publishOrderCreated(any(OmsOrder.class));
        }
    }

    @Test
    void shouldAutoCancelPendingPaymentOrder() {
        initializeTableInfo();
        OrderService orderService = new OrderService(
                orderMapper,
                orderItemMapper,
                submitTokenMapper,
                cartItemMapper,
                checkedCartService,
                addressService,
                paymentService,
                shoppingEventPublisher
        );
        OmsOrder order = new OmsOrder();
        order.setId(88L);
        order.setOrderNo("ORD-001");
        order.setStatus("PENDING_PAYMENT");

        when(orderMapper.selectById(88L)).thenReturn(order);
        when(orderMapper.update(any(), any())).thenReturn(1);

        orderService.autoCancelUnpaidOrder(88L, "AUTO_CANCEL_UNPAID");

        verify(paymentService).closePendingPaymentsForOrder(order, "AUTO_CANCEL_UNPAID");
        verify(orderMapper).update(any(), any());
    }

    @Test
    void shouldSkipAutoCancelWhenOrderAlreadyPaid() {
        initializeTableInfo();
        OrderService orderService = new OrderService(
                orderMapper,
                orderItemMapper,
                submitTokenMapper,
                cartItemMapper,
                checkedCartService,
                addressService,
                paymentService,
                shoppingEventPublisher
        );
        OmsOrder order = new OmsOrder();
        order.setId(88L);
        order.setOrderNo("ORD-001");
        order.setStatus("PAID");

        when(orderMapper.selectById(88L)).thenReturn(order);

        orderService.autoCancelUnpaidOrder(88L, "AUTO_CANCEL_UNPAID");

        verify(paymentService, never()).closePendingPaymentsForOrder(any(), any());
        verify(orderMapper, never()).update(any(), any());
    }

    private void initializeTableInfo() {
        Configuration configuration = new Configuration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, OmsOrder.class);
        TableInfoHelper.initTableInfo(assistant, OmsOrderItem.class);
        TableInfoHelper.initTableInfo(assistant, OmsOrderSubmitToken.class);
        TableInfoHelper.initTableInfo(assistant, OmsCartItem.class);
    }
}
