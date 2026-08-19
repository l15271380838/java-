package com.javashopping.auth.vo;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserProfileVo user
) {
}
