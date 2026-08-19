package com.javashopping.common.enums;

public enum StatusEnum {
    ENABLE,
    DISABLE;

    public static StatusEnum fromCode(String code) {
        for (StatusEnum value : values()) {
            if (value.name().equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unsupported status: " + code);
    }
}
