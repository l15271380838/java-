package com.javashopping.role.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateRoleStatusRequest(@NotBlank(message = "status is required") String status) {
}
