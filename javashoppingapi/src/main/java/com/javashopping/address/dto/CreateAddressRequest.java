package com.javashopping.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAddressRequest(
        @NotBlank(message = "receiverName is required") @Size(max = 64) String receiverName,
        @NotBlank(message = "receiverPhone is required") @Size(max = 32) String receiverPhone,
        @NotBlank(message = "province is required") @Size(max = 64) String province,
        @NotBlank(message = "city is required") @Size(max = 64) String city,
        @NotBlank(message = "district is required") @Size(max = 64) String district,
        @NotBlank(message = "detailAddress is required") @Size(max = 255) String detailAddress
) {
}
