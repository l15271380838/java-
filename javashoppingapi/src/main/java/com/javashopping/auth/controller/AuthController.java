package com.javashopping.auth.controller;

import com.javashopping.auth.dto.LoginRequest;
import com.javashopping.auth.service.AuthService;
import com.javashopping.auth.service.CaptchaService;
import com.javashopping.auth.vo.CaptchaVo;
import com.javashopping.auth.vo.LoginResponse;
import com.javashopping.auth.vo.UserProfileVo;
import com.javashopping.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    public AuthController(AuthService authService, CaptchaService captchaService) {
        this.authService = authService;
        this.captchaService = captchaService;
    }

    @GetMapping("/captcha")
    public ApiResponse<CaptchaVo> captcha() {
        return ApiResponse.success(captchaService.createCaptcha());
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileVo> me() {
        return ApiResponse.success(authService.me());
    }
}
