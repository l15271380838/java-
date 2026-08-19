package com.javashopping.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetUserPasswordRequest(
        @NotBlank(message = "newPassword is required") @Size(min = 6, max = 32) String newPassword
) {
}
