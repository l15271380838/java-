package com.javashopping.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.auth.vo.CaptchaVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class CaptchaServiceTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private CaptchaService captchaService;

    @BeforeEach
    void setUp() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        captchaService = new CaptchaService(stringRedisTemplate);
    }

    @Test
    void shouldCreateCaptchaAndStoreCodeInRedis() {
        CaptchaVo captcha = captchaService.createCaptcha();

        assertNotNull(captcha.captchaId());
        assertEquals(120, captcha.expiresInSeconds());
        org.junit.jupiter.api.Assertions.assertTrue(captcha.imageData().startsWith("data:image/svg+xml;base64,"));
        verify(valueOperations).set(eq("javashopping:captcha:" + captcha.captchaId()), any(String.class), eq(Duration.ofSeconds(120)));
    }

    @Test
    void shouldValidateCaptchaAndDeleteKey() {
        when(valueOperations.get("javashopping:captcha:captcha-1")).thenReturn("a2b3");

        captchaService.validate("captcha-1", "A2B3");

        verify(stringRedisTemplate).delete("javashopping:captcha:captcha-1");
    }

    @Test
    void shouldRejectExpiredCaptcha() {
        when(valueOperations.get("javashopping:captcha:captcha-1")).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> captchaService.validate("captcha-1", "A2B3"));

        assertEquals(ErrorCode.CAPTCHA_INVALID, exception.getErrorCode());
    }
}
