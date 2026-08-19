package com.javashopping.role.controller;

import com.javashopping.common.api.ApiResponse;
import com.javashopping.common.api.PageResponse;
import com.javashopping.role.dto.CreateRoleRequest;
import com.javashopping.role.dto.RolePageQuery;
import com.javashopping.role.dto.UpdateRoleRequest;
import com.javashopping.role.dto.UpdateRoleStatusRequest;
import com.javashopping.role.service.RoleService;
import com.javashopping.role.vo.RoleVo;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    public ApiResponse<RoleVo> create(@Valid @RequestBody CreateRoleRequest request) {
        return ApiResponse.success(roleService.create(request));
    }

    @GetMapping
    public ApiResponse<PageResponse<RoleVo>> page(@Valid RolePageQuery query) {
        return ApiResponse.success(roleService.page(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<RoleVo> getById(@PathVariable Long id) {
        return ApiResponse.success(roleService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<RoleVo> update(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        return ApiResponse.success(roleService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateRoleStatusRequest request) {
        roleService.updateStatus(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResponse.success();
    }
}
