package com.javashopping.common.enums;

public enum OrderStatusEnum {
    PENDING_PAYMENT,
    CANCELLED,
    PAID;

    public static OrderStatusEnum fromCode(String code) {
        for (OrderStatusEnum value : values()) {
            if (value.name().equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unsupported order status: " + code);
    }

    public boolean canCancel() {
        return this == PENDING_PAYMENT;
    }

    public boolean canTransferTo(OrderStatusEnum targetStatus) {
        if (this == targetStatus) {
            return true;
        }
        return switch (this) {
            case PENDING_PAYMENT -> targetStatus == CANCELLED || targetStatus == PAID;
            case CANCELLED, PAID -> false;
        };
    }
}
