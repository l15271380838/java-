package com.javashopping.role.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javashopping.auth.vo.RoleSummaryVo;
import com.javashopping.common.api.PageResponse;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.StatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.role.dto.CreateRoleRequest;
import com.javashopping.role.dto.RolePageQuery;
import com.javashopping.role.dto.UpdateRoleRequest;
import com.javashopping.role.dto.UpdateRoleStatusRequest;
import com.javashopping.role.entity.SysRole;
import com.javashopping.role.mapper.SysRoleMapper;
import com.javashopping.role.vo.RoleVo;
import com.javashopping.user.entity.SysUserRole;
import com.javashopping.user.mapper.SysUserRoleMapper;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    public RoleService(SysRoleMapper roleMapper, SysUserRoleMapper userRoleMapper) {
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
    }

    public RoleVo create(CreateRoleRequest request) {
        assertRoleCodeUnique(request.roleCode(), null);
        SysRole role = new SysRole();
        role.setRoleCode(request.roleCode().trim().toUpperCase());
        role.setRoleName(request.roleName().trim());
        role.setRemark(request.remark());
        role.setStatus(StatusEnum.ENABLE.name());
        roleMapper.insert(role);
        return toRoleVo(role);
    }

    public PageResponse<RoleVo> page(RolePageQuery query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .orderByDesc(SysRole::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(SysRole::getRoleCode, query.getKeyword())
                    .or()
                    .like(SysRole::getRoleName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(SysRole::getStatus, StatusEnum.fromCode(query.getStatus()).name());
        }
        Page<SysRole> page = roleMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResponse.of(page, page.getRecords().stream().map(this::toRoleVo).toList());
    }

    public RoleVo getById(Long id) {
        return toRoleVo(getRole(id));
    }

    public List<RoleSummaryVo> findRoleSummaries(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return roleMapper.selectBatchIds(roleIds).stream()
                .filter(role -> role != null && StatusEnum.fromCode(role.getStatus()) == StatusEnum.ENABLE)
                .map(role -> new RoleSummaryVo(role.getId(), role.getRoleCode(), role.getRoleName()))
                .toList();
    }

    public Map<Long, RoleSummaryVo> findRoleSummaryMap(Collection<Long> roleIds) {
        return findRoleSummaries(roleIds).stream().collect(Collectors.toMap(RoleSummaryVo::id, Function.identity()));
    }

    public List<Long> validateRoleIds(List<Long> roleIds) {
        List<Long> normalized = roleIds == null ? Collections.emptyList() : roleIds.stream().distinct().toList();
        if (normalized.isEmpty()) {
            return normalized;
        }
        List<SysRole> roles = roleMapper.selectBatchIds(normalized);
        if (roles.size() != normalized.size()) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND, "One or more roles do not exist");
        }
        return normalized;
    }

    public RoleVo update(Long id, UpdateRoleRequest request) {
        SysRole role = getRole(id);
        assertRoleCodeUnique(request.roleCode(), id);
        role.setRoleCode(request.roleCode().trim().toUpperCase());
        role.setRoleName(request.roleName().trim());
        role.setRemark(request.remark());
        roleMapper.updateById(role);
        return toRoleVo(roleMapper.selectById(id));
    }

    public void updateStatus(Long id, UpdateRoleStatusRequest request) {
        SysRole role = getRole(id);
        if ("ADMIN".equals(role.getRoleCode()) && StatusEnum.fromCode(request.status()) == StatusEnum.DISABLE) {
            throw new BusinessException(ErrorCode.SYSTEM_USER_PROTECTED, "ADMIN role cannot be disabled");
        }
        role.setStatus(StatusEnum.fromCode(request.status()).name());
        roleMapper.updateById(role);
    }

    @Transactional
    public void delete(Long id) {
        SysRole role = getRole(id);
        long usageCount = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getRoleId, id));
        if (usageCount > 0) {
            throw new BusinessException(ErrorCode.ROLE_IN_USE, "Role is already assigned to users");
        }
        roleMapper.deleteById(role.getId());
    }

    private void assertRoleCodeUnique(String roleCode, Long excludeId) {
        String normalizedRoleCode = roleCode.trim().toUpperCase();
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, normalizedRoleCode);
        if (excludeId != null) {
            wrapper.ne(SysRole::getId, excludeId);
        }
        Long count = roleMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.ROLE_CODE_EXISTS, "Role code already exists");
        }
    }

    private SysRole getRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.ROLE_NOT_FOUND, "Role not found");
        }
        return role;
    }

    private RoleVo toRoleVo(SysRole role) {
        return new RoleVo(
                role.getId(),
                role.getRoleCode(),
                role.getRoleName(),
                role.getRemark(),
                role.getStatus(),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }
}
