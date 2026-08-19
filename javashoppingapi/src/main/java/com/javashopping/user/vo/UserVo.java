package com.javashopping.user.vo;

import com.javashopping.auth.vo.RoleSummaryVo;
import java.time.LocalDateTime;
import java.util.List;

public record UserVo(
        Long id,
        String username,
        String nickname,
        String status,
        List<RoleSummaryVo> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
