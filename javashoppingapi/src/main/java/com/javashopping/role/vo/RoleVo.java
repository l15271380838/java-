package com.javashopping.role.vo;

import java.time.LocalDateTime;

public record RoleVo(
        Long id,
        String roleCode,
        String roleName,
        String remark,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
