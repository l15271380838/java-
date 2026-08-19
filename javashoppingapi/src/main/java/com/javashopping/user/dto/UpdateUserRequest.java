package com.javashopping.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "nickname is required") @Size(max = 64) String nickname
) {
}
