package com.javashopping.common.enums;

public enum PaymentStatusEnum {
    PENDING,
    SUCCESS,
    FAILED,
    CLOSED;

    public static PaymentStatusEnum fromCode(String code) {
        for (PaymentStatusEnum value : values()) {
            if (value.name().equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unsupported payment status: " + code);
    }

    public boolean isTerminal() {
        return this == SUCCESS || this == FAILED || this == CLOSED;
    }
}
