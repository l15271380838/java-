package com.javashopping.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.auth.dto.LoginRequest;
import com.javashopping.auth.security.AuthenticatedUser;
import com.javashopping.auth.security.AuthenticatedUserService;
import com.javashopping.auth.security.JwtService;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.auth.vo.LoginResponse;
import com.javashopping.auth.vo.RoleSummaryVo;
import com.javashopping.auth.vo.UserProfileVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.StatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.role.entity.SysRole;
import com.javashopping.role.mapper.SysRoleMapper;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticatedUserService authenticatedUserService;
    private final PasswordCodec passwordCodec;
    private final JwtService jwtService;
    private final SysRoleMapper roleMapper;
    private final CaptchaService captchaService;

    public AuthService(
            AuthenticatedUserService authenticatedUserService,
            PasswordCodec passwordCodec,
            JwtService jwtService,
            SysRoleMapper roleMapper,
            CaptchaService captchaService
    ) {
        this.authenticatedUserService = authenticatedUserService;
        this.passwordCodec = passwordCodec;
        this.jwtService = jwtService;
        this.roleMapper = roleMapper;
        this.captchaService = captchaService;
    }

    public LoginResponse login(LoginRequest request) {
        captchaService.validate(request.captchaId(), request.captchaCode());
        AuthenticatedUser user = authenticatedUserService.loadByUsername(request.username().trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Username or password is invalid"));
        if (!user.isEnabled()) {
            throw new BusinessException(ErrorCode.USER_DISABLED, "User is disabled");
        }
        if (!passwordCodec.matches(request.password(), user.getSalt(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Username or password is invalid");
        }
        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpiresInSeconds(),
                toUserProfile(user)
        );
    }

    public UserProfileVo me() {
        AuthenticatedUser user = SecurityUtils.currentUser()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
        return toUserProfile(user);
    }

    private UserProfileVo toUserProfile(AuthenticatedUser user) {
        List<RoleSummaryVo> roles = user.getRoleCodes().isEmpty()
                ? Collections.emptyList()
                : roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getRoleCode, user.getRoleCodes()))
                .stream()
                .filter(role -> StatusEnum.fromCode(role.getStatus()) == StatusEnum.ENABLE)
                .map(role -> new RoleSummaryVo(role.getId(), role.getRoleCode(), role.getRoleName()))
                .toList();
        return new UserProfileVo(user.getId(), user.getUsername(), user.getNickname(), user.isEnabled() ? "ENABLE" : "DISABLE", roles);
    }
}
