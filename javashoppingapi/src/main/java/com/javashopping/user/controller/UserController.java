package com.javashopping.user.controller;

import com.javashopping.common.api.ApiResponse;
import com.javashopping.common.api.PageResponse;
import com.javashopping.user.dto.AssignUserRolesRequest;
import com.javashopping.user.dto.CreateUserRequest;
import com.javashopping.user.dto.ResetUserPasswordRequest;
import com.javashopping.user.dto.UpdateUserRequest;
import com.javashopping.user.dto.UpdateUserStatusRequest;
import com.javashopping.user.dto.UserPageQuery;
import com.javashopping.user.service.UserService;
import com.javashopping.user.vo.UserVo;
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
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ApiResponse<UserVo> create(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.success(userService.create(request));
    }

    @GetMapping
    public ApiResponse<PageResponse<UserVo>> page(@Valid UserPageQuery query) {
        return ApiResponse.success(userService.page(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserVo> getById(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserVo> update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.success(userService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest request) {
        userService.updateStatus(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/password")
    public ApiResponse<Void> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody ResetUserPasswordRequest request
    ) {
        userService.resetPassword(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/roles")
    public ApiResponse<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignUserRolesRequest request) {
        userService.assignRoles(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success();
    }
}
