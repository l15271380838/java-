package com.javashopping.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateRoleRequest(
        @NotBlank(message = "roleCode is required") @Size(max = 64) String roleCode,
        @NotBlank(message = "roleName is required") @Size(max = 64) String roleName,
        @Size(max = 255) String remark
) {
}
