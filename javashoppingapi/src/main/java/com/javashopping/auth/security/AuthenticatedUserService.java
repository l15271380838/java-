package com.javashopping.auth.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.common.enums.StatusEnum;
import com.javashopping.role.entity.SysRole;
import com.javashopping.role.mapper.SysRoleMapper;
import com.javashopping.user.entity.SysUser;
import com.javashopping.user.entity.SysUserRole;
import com.javashopping.user.mapper.SysUserMapper;
import com.javashopping.user.mapper.SysUserRoleMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;

    public AuthenticatedUserService(
            SysUserMapper userMapper,
            SysUserRoleMapper userRoleMapper,
            SysRoleMapper roleMapper
    ) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
    }

    public Optional<AuthenticatedUser> loadByUsername(String username) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
        return Optional.ofNullable(user).map(this::toAuthenticatedUser);
    }

    public Optional<AuthenticatedUser> loadByUserId(Long userId) {
        return Optional.ofNullable(userMapper.selectById(userId)).map(this::toAuthenticatedUser);
    }

    private AuthenticatedUser toAuthenticatedUser(SysUser user) {
        List<SysUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getId()));
        if (relations.isEmpty()) {
            return new AuthenticatedUser(
                    user.getId(),
                    user.getUsername(),
                    user.getNickname(),
                    user.getPasswordHash(),
                    user.getSalt(),
                    StatusEnum.fromCode(user.getStatus()),
                    Collections.emptyList()
            );
        }
        Map<Long, SysRole> roleMap = roleMapper.selectBatchIds(relations.stream().map(SysUserRole::getRoleId).toList())
                .stream()
                .collect(Collectors.toMap(SysRole::getId, Function.identity()));
        List<String> roleCodes = relations.stream()
                .map(relation -> roleMap.get(relation.getRoleId()))
                .filter(role -> role != null && StatusEnum.fromCode(role.getStatus()) == StatusEnum.ENABLE)
                .map(SysRole::getRoleCode)
                .distinct()
                .toList();
        return new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getPasswordHash(),
                user.getSalt(),
                StatusEnum.fromCode(user.getStatus()),
                roleCodes
        );
    }
}
