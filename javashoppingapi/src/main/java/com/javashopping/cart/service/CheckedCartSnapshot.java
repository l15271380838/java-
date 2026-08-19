package com.javashopping.cart.service;

import com.javashopping.cart.entity.OmsCartItem;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartSummaryVo;
import java.util.List;

public record CheckedCartSnapshot(List<OmsCartItem> cartItems, List<CartItemVo> items, CartSummaryVo summary) {

    public List<Long> cartItemIds() {
        return cartItems.stream()
                .map(OmsCartItem::getId)
                .toList();
    }
}
