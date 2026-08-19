package com.javashopping.category.controller;

import com.javashopping.category.dto.CategoryPageQuery;
import com.javashopping.category.dto.CreateCategoryRequest;
import com.javashopping.category.dto.UpdateCategoryRequest;
import com.javashopping.category.dto.UpdateCategoryStatusRequest;
import com.javashopping.category.service.CategoryService;
import com.javashopping.category.vo.CategoryVo;
import com.javashopping.common.api.ApiResponse;
import com.javashopping.common.api.PageResponse;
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
@RequestMapping("/api/categories")
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ApiResponse<CategoryVo> create(@Valid @RequestBody CreateCategoryRequest request) {
        return ApiResponse.success(categoryService.create(request));
    }

    @GetMapping
    public ApiResponse<PageResponse<CategoryVo>> page(@Valid CategoryPageQuery query) {
        return ApiResponse.success(categoryService.page(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<CategoryVo> getById(@PathVariable Long id) {
        return ApiResponse.success(categoryService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<CategoryVo> update(@PathVariable Long id, @Valid @RequestBody UpdateCategoryRequest request) {
        return ApiResponse.success(categoryService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryStatusRequest request
    ) {
        categoryService.updateStatus(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.success();
    }
}
