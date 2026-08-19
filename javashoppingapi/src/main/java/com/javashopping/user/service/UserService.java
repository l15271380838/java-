package com.javashopping.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javashopping.auth.service.PasswordCodec;
import com.javashopping.auth.vo.RoleSummaryVo;
import com.javashopping.common.api.PageResponse;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.StatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.role.service.RoleService;
import com.javashopping.user.dto.AssignUserRolesRequest;
import com.javashopping.user.dto.CreateUserRequest;
import com.javashopping.user.dto.ResetUserPasswordRequest;
import com.javashopping.user.dto.UpdateUserRequest;
import com.javashopping.user.dto.UpdateUserStatusRequest;
import com.javashopping.user.dto.UserPageQuery;
import com.javashopping.user.entity.SysUser;
import com.javashopping.user.entity.SysUserRole;
import com.javashopping.user.mapper.SysUserMapper;
import com.javashopping.user.mapper.SysUserRoleMapper;
import com.javashopping.user.vo.UserVo;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private static final String SUPER_ADMIN_USERNAME = "admin";

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final PasswordCodec passwordCodec;

    public UserService(
            SysUserMapper userMapper,
            SysUserRoleMapper userRoleMapper,
            RoleService roleService,
            PasswordCodec passwordCodec
    ) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleService = roleService;
        this.passwordCodec = passwordCodec;
    }

    @Transactional
    public UserVo create(CreateUserRequest request) {
        assertUsernameUnique(request.username(), null);
        List<Long> roleIds = roleService.validateRoleIds(request.roleIds());
        SysUser user = new SysUser();
        user.setUsername(request.username().trim());
        user.setNickname(request.nickname().trim());
        String salt = passwordCodec.generateSalt();
        user.setSalt(salt);
        user.setPasswordHash(passwordCodec.encode(request.password(), salt));
        user.setStatus(StatusEnum.ENABLE.name());
        userMapper.insert(user);
        replaceRoles(user.getId(), roleIds);
        return getById(user.getId());
    }

    public PageResponse<UserVo> page(UserPageQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .orderByDesc(SysUser::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(SysUser::getUsername, query.getKeyword())
                    .or()
                    .like(SysUser::getNickname, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(SysUser::getStatus, StatusEnum.fromCode(query.getStatus()).name());
        }
        Page<SysUser> page = userMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        Map<Long, List<RoleSummaryVo>> roleSummaryMap = buildRoleSummaryMap(page.getRecords().stream()
                .map(SysUser::getId)
                .toList());
        return PageResponse.of(page, page.getRecords().stream()
                .map(user -> toUserVo(user, roleSummaryMap.getOrDefault(user.getId(), Collections.emptyList())))
                .toList());
    }

    public UserVo getById(Long id) {
        SysUser user = getUser(id);
        return toUserVo(user, buildRoleSummaryMap(List.of(id)).getOrDefault(id, Collections.emptyList()));
    }

    public UserVo update(Long id, UpdateUserRequest request) {
        SysUser user = getUser(id);
        user.setNickname(request.nickname().trim());
        userMapper.updateById(user);
        return getById(id);
    }

    public void updateStatus(Long id, UpdateUserStatusRequest request) {
        SysUser user = getUser(id);
        protectSuperAdmin(user);
        user.setStatus(StatusEnum.fromCode(request.status()).name());
        userMapper.updateById(user);
    }

    public void resetPassword(Long id, ResetUserPasswordRequest request) {
        SysUser user = getUser(id);
        String salt = passwordCodec.generateSalt();
        user.setSalt(salt);
        user.setPasswordHash(passwordCodec.encode(request.newPassword(), salt));
        userMapper.updateById(user);
    }

    @Transactional
    public void assignRoles(Long id, AssignUserRolesRequest request) {
        SysUser user = getUser(id);
        protectSuperAdmin(user);
        List<Long> roleIds = roleService.validateRoleIds(request.roleIds());
        replaceRoles(user.getId(), roleIds);
    }

    @Transactional
    public void delete(Long id) {
        SysUser user = getUser(id);
        protectSuperAdmin(user);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        userMapper.deleteById(id);
    }

    public Map<Long, List<RoleSummaryVo>> buildRoleSummaryMap(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysUserRole> relations = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .in(SysUserRole::getUserId, userIds));
        if (relations.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, RoleSummaryVo> roleSummaryMap = roleService.findRoleSummaryMap(relations.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toSet()));
        Map<Long, List<RoleSummaryVo>> result = new HashMap<>();
        for (SysUserRole relation : relations) {
            RoleSummaryVo roleSummaryVo = roleSummaryMap.get(relation.getRoleId());
            if (roleSummaryVo == null) {
                continue;
            }
            result.computeIfAbsent(relation.getUserId(), key -> new java.util.ArrayList<>()).add(roleSummaryVo);
        }
        return result;
    }

    private void replaceRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole relation = new SysUserRole();
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            userRoleMapper.insert(relation);
        }
    }

    private void assertUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username.trim());
        if (excludeId != null) {
            wrapper.ne(SysUser::getId, excludeId);
        }
        Long count = userMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "Username already exists");
        }
    }

    private SysUser getUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found");
        }
        return user;
    }

    private void protectSuperAdmin(SysUser user) {
        if (SUPER_ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BusinessException(ErrorCode.SYSTEM_USER_PROTECTED, "Super admin cannot be modified by this action");
        }
    }

    private UserVo toUserVo(SysUser user, List<RoleSummaryVo> roles) {
        return new UserVo(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getStatus(),
                roles,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
