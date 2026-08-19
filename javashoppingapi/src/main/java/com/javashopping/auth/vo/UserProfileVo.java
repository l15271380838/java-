package com.javashopping.auth.vo;

import java.util.List;

public record UserProfileVo(Long id, String username, String nickname, String status, List<RoleSummaryVo> roles) {
}
