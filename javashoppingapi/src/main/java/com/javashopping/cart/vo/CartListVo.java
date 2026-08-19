package com.javashopping.cart.vo;

import java.util.List;

public record CartListVo(List<CartItemVo> items, CartSummaryVo summary) {
}
