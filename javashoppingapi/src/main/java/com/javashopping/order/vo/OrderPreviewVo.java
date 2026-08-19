package com.javashopping.order.vo;

import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartSummaryVo;
import java.util.List;

public record OrderPreviewVo(List<CartItemVo> items, CartSummaryVo summary, String submitToken) {
}
