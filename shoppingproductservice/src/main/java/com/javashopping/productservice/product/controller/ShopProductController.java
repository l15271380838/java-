package com.javashopping.productservice.product.controller;

import com.javashopping.productservice.category.vo.CategorySummaryVo;
import com.javashopping.productservice.common.api.ApiResponse;
import com.javashopping.productservice.common.api.PageResponse;
import com.javashopping.productservice.product.dto.ShopProductPageQuery;
import com.javashopping.productservice.product.service.ShopProductService;
import com.javashopping.productservice.product.vo.ShopProductVo;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/shop/products")
public class ShopProductController {

    private final ShopProductService shopProductService;

    public ShopProductController(ShopProductService shopProductService) {
        this.shopProductService = shopProductService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ShopProductVo>> page(ShopProductPageQuery query) {
        return ApiResponse.success(shopProductService.page(query));
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategorySummaryVo>> categories() {
        return ApiResponse.success(shopProductService.enabledCategories());
    }

    @GetMapping("/{id}")
    public ApiResponse<ShopProductVo> getById(@PathVariable Long id) {
        return ApiResponse.success(shopProductService.getById(id));
    }
}
