package com.javashopping.order.vo;

public record OrderAddressSnapshotVo(
        String receiverName,
        String receiverPhone,
        String province,
        String city,
        String district,
        String detailAddress
) {
}
