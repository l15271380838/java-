package com.javashopping.auth.vo;

public record CaptchaVo(
        String captchaId,
        String imageData,
        long expiresInSeconds
) {
}
