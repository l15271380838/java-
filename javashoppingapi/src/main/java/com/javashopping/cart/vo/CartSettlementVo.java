package com.javashopping.cart.vo;

import java.util.List;

public record CartSettlementVo(List<CartItemVo> items, CartSummaryVo summary) {
}
