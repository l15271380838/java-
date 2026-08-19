package com.javashopping.auth.service;

import com.javashopping.auth.vo.CaptchaVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CaptchaService {

    private static final String KEY_PREFIX = "javashopping:captcha:";
    private static final String CODE_SOURCE = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 4;
    private static final Duration CAPTCHA_TTL = Duration.ofSeconds(120);

    private final StringRedisTemplate stringRedisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    public CaptchaService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public CaptchaVo createCaptcha() {
        String captchaId = UUID.randomUUID().toString();
        String code = randomCode();
        stringRedisTemplate.opsForValue().set(toKey(captchaId), code.toLowerCase(Locale.ROOT), CAPTCHA_TTL);
        String imageData = "data:image/svg+xml;base64,"
                + Base64.getEncoder().encodeToString(toSvg(code).getBytes(StandardCharsets.UTF_8));
        return new CaptchaVo(captchaId, imageData, CAPTCHA_TTL.toSeconds());
    }

    public void validate(String captchaId, String captchaCode) {
        if (!StringUtils.hasText(captchaId) || !StringUtils.hasText(captchaCode)) {
            throw invalidCaptcha();
        }
        String key = toKey(captchaId.trim());
        String expected = stringRedisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(expected)) {
            throw invalidCaptcha();
        }
        stringRedisTemplate.delete(key);
        if (!expected.equals(captchaCode.trim().toLowerCase(Locale.ROOT))) {
            throw invalidCaptcha();
        }
    }

    private String randomCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_SOURCE.charAt(secureRandom.nextInt(CODE_SOURCE.length())));
        }
        return code.toString();
    }

    private String toKey(String captchaId) {
        return KEY_PREFIX + captchaId;
    }

    private String toSvg(String code) {
        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="120" height="40" viewBox="0 0 120 40">
                  <rect width="120" height="40" rx="6" fill="#f6f8fb"/>
                  <path d="M8 30 C30 6, 45 34, 68 12 S96 8,112 28" fill="none" stroke="#9aa7b5" stroke-width="2"/>
                  <text x="60" y="27" text-anchor="middle" font-family="Arial, sans-serif" font-size="22" font-weight="700" letter-spacing="5" fill="#1f2937">%s</text>
                </svg>
                """.formatted(code);
    }

    private BusinessException invalidCaptcha() {
        return new BusinessException(ErrorCode.CAPTCHA_INVALID, "Captcha is expired or invalid");
    }
}
