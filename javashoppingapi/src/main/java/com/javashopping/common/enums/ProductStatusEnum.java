package com.javashopping.common.enums;

public enum ProductStatusEnum {
    DRAFT,
    ON_SALE,
    OFF_SALE;

    public static ProductStatusEnum fromCode(String code) {
        for (ProductStatusEnum value : values()) {
            if (value.name().equalsIgnoreCase(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unsupported product status: " + code);
    }

    public boolean canTransferTo(ProductStatusEnum targetStatus) {
        if (this == targetStatus) {
            return true;
        }
        return switch (this) {
            case DRAFT -> targetStatus == ON_SALE;
            case ON_SALE -> targetStatus == OFF_SALE;
            case OFF_SALE -> targetStatus == ON_SALE;
        };
    }
}
