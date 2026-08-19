package com.javashopping.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateUserRequest(
        @NotBlank(message = "username is required") @Size(max = 64) String username,
        @NotBlank(message = "nickname is required") @Size(max = 64) String nickname,
        @NotBlank(message = "password is required") @Size(min = 6, max = 32) String password,
        List<Long> roleIds
) {
}
