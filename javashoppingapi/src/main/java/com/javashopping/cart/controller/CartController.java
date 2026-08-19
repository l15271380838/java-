package com.javashopping.cart.controller;

import com.javashopping.cart.dto.AddCartItemRequest;
import com.javashopping.cart.dto.UpdateCartItemCheckedRequest;
import com.javashopping.cart.dto.UpdateCartItemQuantityRequest;
import com.javashopping.cart.service.CartService;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartListVo;
import com.javashopping.cart.vo.CartSettlementVo;
import com.javashopping.common.api.ApiResponse;
import jakarta.validation.Valid;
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
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartListVo> list() {
        return ApiResponse.success(cartService.list());
    }

    @PostMapping("/items")
    public ApiResponse<CartItemVo> addItem(@Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.success(cartService.addItem(request));
    }

    @PutMapping("/items/{id}/quantity")
    public ApiResponse<Void> updateQuantity(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCartItemQuantityRequest request
    ) {
        cartService.updateQuantity(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/items/{id}/checked")
    public ApiResponse<Void> updateChecked(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCartItemCheckedRequest request
    ) {
        cartService.updateChecked(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/items/{id}")
    public ApiResponse<Void> deleteItem(@PathVariable Long id) {
        cartService.deleteItem(id);
        return ApiResponse.success();
    }

    @GetMapping("/settlement")
    public ApiResponse<CartSettlementVo> settlement() {
        return ApiResponse.success(cartService.settlement());
    }
}
