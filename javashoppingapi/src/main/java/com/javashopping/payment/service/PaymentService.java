package com.javashopping.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.OrderStatusEnum;
import com.javashopping.common.enums.PaymentStatusEnum;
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
import com.javashopping.product.mapper.PmsProductMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final DateTimeFormatter PAYMENT_NO_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String DEFAULT_CHANNEL = "MOCK";
    private static final String PAYMENT_FAILED_CANCEL_REASON = "PAYMENT_FAILED";

    private final OmsPaymentMapper paymentMapper;
    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final PmsProductMapper productMapper;
    private final ShoppingEventPublisher shoppingEventPublisher;

    public PaymentService(
            OmsPaymentMapper paymentMapper,
            OmsOrderMapper orderMapper,
            OmsOrderItemMapper orderItemMapper,
            PmsProductMapper productMapper,
            ShoppingEventPublisher shoppingEventPublisher
    ) {
        this.paymentMapper = paymentMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.shoppingEventPublisher = shoppingEventPublisher;
    }

    @Transactional
    public PaymentVo create(CreatePaymentRequest request) {
        Long userId = currentUserId();
        OmsOrder order = getOwnedOrder(request.orderId(), userId);
        OrderStatusEnum orderStatus = OrderStatusEnum.fromCode(order.getStatus());
        if (orderStatus == OrderStatusEnum.CANCELLED) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "Cancelled order cannot be paid");
        }

        OmsPayment reusablePayment = findLatestPayment(order.getId(), userId);
        if (reusablePayment != null) {
            PaymentStatusEnum paymentStatus = PaymentStatusEnum.fromCode(reusablePayment.getStatus());
            if (paymentStatus == PaymentStatusEnum.PENDING || paymentStatus == PaymentStatusEnum.SUCCESS) {
                log.info("Reuse payment. paymentNo={}, orderId={}, status={}",
                        reusablePayment.getPaymentNo(), order.getId(), reusablePayment.getStatus());
                return toVo(reusablePayment);
            }
            throw new BusinessException(ErrorCode.PAYMENT_STATUS_INVALID, "Order already has a terminal payment");
        }

        if (orderStatus == OrderStatusEnum.PAID) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "Paid order cannot create another payment");
        }

        OmsPayment payment = buildPayment(order, normalizeChannel(request.channel()));
        try {
            paymentMapper.insert(payment);
        } catch (DuplicateKeyException exception) {
            OmsPayment concurrentPayment = findLatestPayment(order.getId(), userId);
            if (concurrentPayment != null) {
                return toVo(concurrentPayment);
            }
            throw exception;
        }
        deductInventory(payment);
        log.info("Create payment and deduct inventory. paymentNo={}, orderId={}", payment.getPaymentNo(), order.getId());
        return toVo(paymentMapper.selectById(payment.getId()));
    }

    @Transactional
    public PaymentVo callback(PaymentCallbackRequest request) {
        OmsPayment payment = getOwnedPayment(request.paymentNo().trim());
        PaymentStatusEnum status = PaymentStatusEnum.fromCode(payment.getStatus());
        if (status.isTerminal()) {
            log.info("Ignore duplicated payment callback. paymentNo={}, currentStatus={}",
                    payment.getPaymentNo(), payment.getStatus());
            return toVo(payment);
        }
        if (Boolean.TRUE.equals(request.success())) {
            return markSuccess(payment, request);
        }
        return markFailed(payment, request);
    }

    @Transactional
    public void closePendingPaymentsForOrder(OmsOrder order, String reason) {
        List<OmsPayment> pendingPayments = paymentMapper.selectList(new LambdaQueryWrapper<OmsPayment>()
                .eq(OmsPayment::getOrderId, order.getId())
                .eq(OmsPayment::getStatus, PaymentStatusEnum.PENDING.name())
                .orderByAsc(OmsPayment::getId));
        for (OmsPayment payment : pendingPayments) {
            int updated = paymentMapper.update(new OmsPayment(), new LambdaUpdateWrapper<OmsPayment>()
                    .eq(OmsPayment::getId, payment.getId())
                    .eq(OmsPayment::getStatus, PaymentStatusEnum.PENDING.name())
                    .set(OmsPayment::getStatus, PaymentStatusEnum.CLOSED.name())
                    .set(OmsPayment::getClosedAt, LocalDateTime.now())
                    .set(OmsPayment::getClosedReason, reason));
            if (updated == 0) {
                continue;
            }
            rollbackInventory(payment);
            log.info("Close payment and rollback inventory. paymentNo={}, orderId={}, reason={}",
                    payment.getPaymentNo(), order.getId(), reason);
        }
    }

    private PaymentVo markSuccess(OmsPayment payment, PaymentCallbackRequest request) {
        OmsOrder order = orderMapper.selectById(payment.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found");
        }
        if (!OrderStatusEnum.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "Order status does not allow payment success");
        }

        LocalDateTime now = LocalDateTime.now();
        int paymentUpdated = paymentMapper.update(new OmsPayment(), new LambdaUpdateWrapper<OmsPayment>()
                .eq(OmsPayment::getId, payment.getId())
                .eq(OmsPayment::getStatus, PaymentStatusEnum.PENDING.name())
                .set(OmsPayment::getStatus, PaymentStatusEnum.SUCCESS.name())
                .set(OmsPayment::getCallbackTradeNo, normalizeTradeNo(request.tradeNo()))
                .set(OmsPayment::getCallbackPayload, buildCallbackPayload(request))
                .set(OmsPayment::getPaidAt, now));
        if (paymentUpdated == 0) {
            return toVo(paymentMapper.selectById(payment.getId()));
        }

        int orderUpdated = orderMapper.update(new OmsOrder(), new LambdaUpdateWrapper<OmsOrder>()
                .eq(OmsOrder::getId, payment.getOrderId())
                .eq(OmsOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.name())
                .set(OmsOrder::getStatus, OrderStatusEnum.PAID.name()));
        if (orderUpdated == 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "Order status does not allow payment success");
        }
        shoppingEventPublisher.publishPaymentSucceeded(payment);
        log.info("Payment callback success. paymentNo={}, orderId={}", payment.getPaymentNo(), payment.getOrderId());
        return toVo(paymentMapper.selectById(payment.getId()));
    }

    private PaymentVo markFailed(OmsPayment payment, PaymentCallbackRequest request) {
        LocalDateTime now = LocalDateTime.now();
        int paymentUpdated = paymentMapper.update(new OmsPayment(), new LambdaUpdateWrapper<OmsPayment>()
                .eq(OmsPayment::getId, payment.getId())
                .eq(OmsPayment::getStatus, PaymentStatusEnum.PENDING.name())
                .set(OmsPayment::getStatus, PaymentStatusEnum.FAILED.name())
                .set(OmsPayment::getCallbackTradeNo, normalizeTradeNo(request.tradeNo()))
                .set(OmsPayment::getCallbackPayload, buildCallbackPayload(request))
                .set(OmsPayment::getFailedAt, now)
                .set(OmsPayment::getFailureReason, normalizeFailureReason(request.failureReason())));
        if (paymentUpdated == 0) {
            return toVo(paymentMapper.selectById(payment.getId()));
        }

        rollbackInventory(payment);
        orderMapper.update(new OmsOrder(), new LambdaUpdateWrapper<OmsOrder>()
                .eq(OmsOrder::getId, payment.getOrderId())
                .eq(OmsOrder::getStatus, OrderStatusEnum.PENDING_PAYMENT.name())
                .set(OmsOrder::getStatus, OrderStatusEnum.CANCELLED.name())
                .set(OmsOrder::getCancelledAt, now)
                .set(OmsOrder::getCancelledReason, PAYMENT_FAILED_CANCEL_REASON));
        log.info("Payment callback failed. paymentNo={}, orderId={}", payment.getPaymentNo(), payment.getOrderId());
        return toVo(paymentMapper.selectById(payment.getId()));
    }

    private void deductInventory(OmsPayment payment) {
        for (Map.Entry<Long, Integer> entry : aggregateOrderQuantities(payment.getOrderId()).entrySet()) {
            int updated = productMapper.deductStock(entry.getKey(), entry.getValue());
            if (updated == 0) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, "Product stock is not enough");
            }
        }
        payment.setInventoryDeducted(1);
        paymentMapper.updateById(payment);
    }

    private void rollbackInventory(OmsPayment payment) {
        if (payment.getInventoryDeducted() == null || payment.getInventoryDeducted() != 1) {
            return;
        }
        aggregateOrderQuantities(payment.getOrderId())
                .forEach((productId, quantity) -> productMapper.rollbackStock(productId, quantity));
        paymentMapper.update(new OmsPayment(), new LambdaUpdateWrapper<OmsPayment>()
                .eq(OmsPayment::getId, payment.getId())
                .eq(OmsPayment::getInventoryDeducted, 1)
                .set(OmsPayment::getInventoryDeducted, 0));
    }

    private Map<Long, Integer> aggregateOrderQuantities(Long orderId) {
        List<OmsOrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OmsOrderItem>()
                .eq(OmsOrderItem::getOrderId, orderId));
        if (items.isEmpty()) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order items not found");
        }
        return items.stream()
                .collect(Collectors.groupingBy(
                        OmsOrderItem::getProductId,
                        Collectors.summingInt(item -> item.getQuantity() == null ? 0 : item.getQuantity())
                ));
    }

    private OmsPayment findLatestPayment(Long orderId, Long userId) {
        List<OmsPayment> payments = paymentMapper.selectList(new LambdaQueryWrapper<OmsPayment>()
                .eq(OmsPayment::getOrderId, orderId)
                .eq(OmsPayment::getUserId, userId)
                .orderByDesc(OmsPayment::getId));
        return payments.isEmpty() ? null : payments.get(0);
    }

    private OmsOrder getOwnedOrder(Long orderId, Long userId) {
        OmsOrder order = orderMapper.selectOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getUserId, userId));
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found");
        }
        return order;
    }

    private OmsPayment getOwnedPayment(String paymentNo) {
        OmsPayment payment = paymentMapper.selectOne(new LambdaQueryWrapper<OmsPayment>()
                .eq(OmsPayment::getPaymentNo, paymentNo)
                .eq(OmsPayment::getUserId, currentUserId()));
        if (payment == null) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND, "Payment not found");
        }
        return payment;
    }

    private OmsPayment buildPayment(OmsOrder order, String channel) {
        OmsPayment payment = new OmsPayment();
        payment.setPaymentNo(generatePaymentNo());
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(order.getUserId());
        payment.setAmount(order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount());
        payment.setChannel(channel);
        payment.setStatus(PaymentStatusEnum.PENDING.name());
        payment.setInventoryDeducted(0);
        return payment;
    }

    private PaymentVo toVo(OmsPayment payment) {
        return new PaymentVo(
                payment.getId(),
                payment.getPaymentNo(),
                payment.getOrderId(),
                payment.getOrderNo(),
                payment.getAmount(),
                payment.getChannel(),
                payment.getStatus(),
                payment.getInventoryDeducted() != null && payment.getInventoryDeducted() == 1,
                payment.getCallbackTradeNo(),
                payment.getPaidAt(),
                payment.getFailedAt(),
                payment.getFailureReason(),
                payment.getClosedAt(),
                payment.getClosedReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }

    private String normalizeChannel(String channel) {
        return StringUtils.hasText(channel) ? channel.trim().toUpperCase() : DEFAULT_CHANNEL;
    }

    private String normalizeTradeNo(String tradeNo) {
        return StringUtils.hasText(tradeNo) ? tradeNo.trim() : null;
    }

    private String normalizeFailureReason(String failureReason) {
        return StringUtils.hasText(failureReason) ? failureReason.trim() : "PAYMENT_CALLBACK_FAILED";
    }

    private String buildCallbackPayload(PaymentCallbackRequest request) {
        String payload = "success=" + request.success()
                + ",tradeNo=" + normalizeTradeNo(request.tradeNo())
                + ",failureReason=" + normalizeFailureReason(request.failureReason());
        return payload.length() > 500 ? payload.substring(0, 500) : payload;
    }

    private String generatePaymentNo() {
        return "PAY"
                + LocalDateTime.now().format(PAYMENT_NO_TIME_FORMAT)
                + ThreadLocalRandom.current().nextInt(100000, 999999);
    }

    private Long currentUserId() {
        return SecurityUtils.currentUserId()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
    }
}
