package com.javashopping.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.javashopping.address.service.AddressService;
import com.javashopping.address.vo.AddressVo;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.cart.service.CheckedCartService;
import com.javashopping.cart.service.CheckedCartSnapshot;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.OrderStatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.mq.service.ShoppingEventPublisher;
import com.javashopping.order.dto.CreateOrderRequest;
import com.javashopping.order.entity.OmsOrder;
import com.javashopping.order.entity.OmsOrderItem;
import com.javashopping.order.entity.OmsOrderSubmitToken;
import com.javashopping.order.mapper.OmsOrderItemMapper;
import com.javashopping.order.mapper.OmsOrderMapper;
import com.javashopping.order.mapper.OmsOrderSubmitTokenMapper;
import com.javashopping.order.vo.OrderAddressSnapshotVo;
import com.javashopping.order.vo.OrderItemVo;
import com.javashopping.order.vo.OrderPreviewVo;
import com.javashopping.order.vo.OrderSummaryVo;
import com.javashopping.order.vo.OrderVo;
import com.javashopping.cart.mapper.OmsCartItemMapper;
import com.javashopping.payment.service.PaymentService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final String CANCELLED_REASON = "USER_CANCELLED";
    private static final DateTimeFormatter ORDER_NO_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final OmsOrderSubmitTokenMapper submitTokenMapper;
    private final OmsCartItemMapper cartItemMapper;
    private final CheckedCartService checkedCartService;
    private final AddressService addressService;
    private final PaymentService paymentService;
    private final ShoppingEventPublisher shoppingEventPublisher;

    public OrderService(
            OmsOrderMapper orderMapper,
            OmsOrderItemMapper orderItemMapper,
            OmsOrderSubmitTokenMapper submitTokenMapper,
            OmsCartItemMapper cartItemMapper,
            CheckedCartService checkedCartService,
            AddressService addressService,
            PaymentService paymentService,
            ShoppingEventPublisher shoppingEventPublisher
    ) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.submitTokenMapper = submitTokenMapper;
        this.cartItemMapper = cartItemMapper;
        this.checkedCartService = checkedCartService;
        this.addressService = addressService;
        this.paymentService = paymentService;
        this.shoppingEventPublisher = shoppingEventPublisher;
    }

    public OrderPreviewVo preview() {
        Long userId = currentUserId();
        clearActiveSubmitTokens(userId);
        CheckedCartSnapshot snapshot = checkedCartService.getCheckedSnapshotForCurrentUser();
        OmsOrderSubmitToken submitToken = new OmsOrderSubmitToken();
        submitToken.setSubmitToken(generateSubmitToken());
        submitToken.setUserId(userId);
        submitToken.setConsumed(0);
        submitTokenMapper.insert(submitToken);
        return new OrderPreviewVo(snapshot.items(), snapshot.summary(), submitToken.getSubmitToken());
    }

    @Transactional
    public OrderVo create(CreateOrderRequest request) {
        Long userId = currentUserId();
        AddressVo address = addressService.getById(request.addressId());
        OmsOrderSubmitToken submitToken = getSubmitToken(userId, request.submitToken().trim());
        consumeSubmitToken(submitToken);

        CheckedCartSnapshot snapshot = checkedCartService.getCheckedSnapshotForCurrentUser();
        OmsOrder order = buildOrder(address, snapshot);
        orderMapper.insert(order);

        snapshot.items().forEach(item -> orderItemMapper.insert(buildOrderItem(order.getId(), userId, item)));

        OmsOrderSubmitToken consumedToken = new OmsOrderSubmitToken();
        consumedToken.setId(submitToken.getId());
        consumedToken.setOrderId(order.getId());
        consumedToken.setConsumedAt(LocalDateTime.now());
        submitTokenMapper.updateById(consumedToken);
        clearActiveSubmitTokens(userId);

        if (!snapshot.cartItemIds().isEmpty()) {
            cartItemMapper.hardDeleteBatchIds(snapshot.cartItemIds());
        }
        OrderVo orderVo = getById(order.getId());
        shoppingEventPublisher.publishOrderCreated(order);
        return orderVo;
    }

    public List<OrderVo> list() {
        List<OmsOrder> orders = orderMapper.selectList(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getUserId, currentUserId())
                .orderByDesc(OmsOrder::getId));
        return buildOrderVos(orders);
    }

    public OrderVo getById(Long id) {
        return buildOrderVos(List.of(getOwnedOrder(id))).get(0);
    }

    @Transactional
    public void cancel(Long id) {
        OmsOrder order = getOwnedOrder(id);
        OrderStatusEnum status = OrderStatusEnum.fromCode(order.getStatus());
        if (!status.canCancel()) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "Order status does not allow cancellation");
        }
        paymentService.closePendingPaymentsForOrder(order, CANCELLED_REASON);
        order.setStatus(OrderStatusEnum.CANCELLED.name());
        order.setCancelledAt(LocalDateTime.now());
        order.setCancelledReason(CANCELLED_REASON);
        orderMapper.updateById(order);
    }

    @Transactional
    public boolean autoCancelUnpaidOrder(Long id, String reason) {
        OmsOrder order = orderMapper.selectById(id);
        if (order == null) {
            log.info("Skip auto cancel because order not found. orderId={}", id);
            return false;
        }
        if (!OrderStatusEnum.PENDING_PAYMENT.name().equals(order.getStatus())) {
            log.info("Skip auto cancel because order is not pending payment. orderId={}, status={}",
                    id, order.getStatus());
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        paymentService.closePendingPaymentsForOrder(order, reason);
        int updated = orderMapper.update(new OmsOrder(), new LambdaUpdateWrapper<OmsOrder>()
                .eq(OmsOrder::getId, id)
                .eq(OmsOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.name())
                .set(OmsOrder::getStatus, OrderStatusEnum.CANCELLED.name())
                .set(OmsOrder::getCancelledAt, now)
                .set(OmsOrder::getCancelledReason, reason));
        if (updated == 0) {
            log.info("Skip auto cancel because order status changed concurrently. orderId={}", id);
            return false;
        }
        log.info("Auto cancel unpaid order. orderId={}, orderNo={}, reason={}",
                id, order.getOrderNo(), reason);
        return true;
    }

    private List<OrderVo> buildOrderVos(List<OmsOrder> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, List<OrderItemVo>> itemMap = orderItemMapper.selectList(new LambdaQueryWrapper<OmsOrderItem>()
                        .in(OmsOrderItem::getOrderId, orders.stream()
                                .map(OmsOrder::getId)
                                .toList())
                        .orderByAsc(OmsOrderItem::getId))
                .stream()
                .collect(Collectors.groupingBy(
                        OmsOrderItem::getOrderId,
                        Collectors.mapping(this::toItemVo, Collectors.toList())
                ));

        return orders.stream()
                .map(order -> toVo(order, itemMap.getOrDefault(order.getId(), Collections.emptyList())))
                .toList();
    }

    private OrderVo toVo(OmsOrder order, List<OrderItemVo> items) {
        return new OrderVo(
                order.getId(),
                order.getOrderNo(),
                order.getStatus(),
                new OrderAddressSnapshotVo(
                        order.getReceiverName(),
                        order.getReceiverPhone(),
                        order.getReceiverProvince(),
                        order.getReceiverCity(),
                        order.getReceiverDistrict(),
                        order.getReceiverDetailAddress()
                ),
                items,
                new OrderSummaryVo(
                        safeInteger(order.getItemCount()),
                        safeInteger(order.getTotalQuantity()),
                        safeAmount(order.getTotalAmount()),
                        safeAmount(order.getPayAmount())
                ),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getCancelledAt(),
                order.getCancelledReason()
        );
    }

    private OmsOrder buildOrder(AddressVo address, CheckedCartSnapshot snapshot) {
        OmsOrder order = new OmsOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(currentUserId());
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.name());
        order.setReceiverName(address.receiverName());
        order.setReceiverPhone(address.receiverPhone());
        order.setReceiverProvince(address.province());
        order.setReceiverCity(address.city());
        order.setReceiverDistrict(address.district());
        order.setReceiverDetailAddress(address.detailAddress());
        order.setItemCount(snapshot.items().size());
        order.setTotalQuantity(snapshot.summary().totalQuantity());
        order.setTotalAmount(snapshot.summary().checkedAmount());
        order.setPayAmount(snapshot.summary().checkedAmount());
        return order;
    }

    private OmsOrderItem buildOrderItem(Long orderId, Long userId, CartItemVo item) {
        OmsOrderItem orderItem = new OmsOrderItem();
        orderItem.setOrderId(orderId);
        orderItem.setUserId(userId);
        orderItem.setProductId(item.productId());
        orderItem.setCategoryId(item.categoryId());
        orderItem.setProductName(item.productName());
        orderItem.setProductSn(item.productSn());
        orderItem.setCategoryName(item.categoryName());
        orderItem.setProductPrice(item.price());
        orderItem.setQuantity(item.quantity());
        orderItem.setSubtotalAmount(item.subtotalAmount());
        return orderItem;
    }

    private OrderItemVo toItemVo(OmsOrderItem item) {
        return new OrderItemVo(
                item.getId(),
                item.getProductId(),
                item.getCategoryId(),
                item.getProductName(),
                item.getProductSn(),
                item.getCategoryName(),
                item.getProductPrice(),
                item.getQuantity(),
                item.getSubtotalAmount()
        );
    }

    private OmsOrder getOwnedOrder(Long id) {
        OmsOrder order = orderMapper.selectOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, id)
                .eq(OmsOrder::getUserId, currentUserId()));
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found");
        }
        return order;
    }

    private OmsOrderSubmitToken getSubmitToken(Long userId, String token) {
        OmsOrderSubmitToken submitToken = submitTokenMapper.selectOne(new LambdaQueryWrapper<OmsOrderSubmitToken>()
                .eq(OmsOrderSubmitToken::getUserId, userId)
                .eq(OmsOrderSubmitToken::getSubmitToken, token));
        if (submitToken == null || submitToken.getConsumed() == null || submitToken.getConsumed() != 0) {
            throw new BusinessException(ErrorCode.ORDER_SUBMIT_TOKEN_INVALID, "Order submit token is invalid");
        }
        return submitToken;
    }

    private void consumeSubmitToken(OmsOrderSubmitToken submitToken) {
        int updated = submitTokenMapper.update(new OmsOrderSubmitToken(), new LambdaUpdateWrapper<OmsOrderSubmitToken>()
                .eq(OmsOrderSubmitToken::getId, submitToken.getId())
                .eq(OmsOrderSubmitToken::getConsumed, 0)
                .set(OmsOrderSubmitToken::getConsumed, 1));
        if (updated == 0) {
            throw new BusinessException(ErrorCode.ORDER_SUBMIT_TOKEN_INVALID, "Order submit token is invalid");
        }
    }

    private void clearActiveSubmitTokens(Long userId) {
        submitTokenMapper.delete(new LambdaQueryWrapper<OmsOrderSubmitToken>()
                .eq(OmsOrderSubmitToken::getUserId, userId)
                .eq(OmsOrderSubmitToken::getConsumed, 0));
    }

    private String generateSubmitToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String generateOrderNo() {
        return "ORD"
                + LocalDateTime.now().format(ORDER_NO_TIME_FORMAT)
                + ThreadLocalRandom.current().nextInt(100000, 999999);
    }

    private int safeInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Long currentUserId() {
        return SecurityUtils.currentUserId()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
    }
}
