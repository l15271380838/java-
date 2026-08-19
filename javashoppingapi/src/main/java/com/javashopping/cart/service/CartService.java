package com.javashopping.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.cart.dto.AddCartItemRequest;
import com.javashopping.cart.dto.UpdateCartItemCheckedRequest;
import com.javashopping.cart.dto.UpdateCartItemQuantityRequest;
import com.javashopping.cart.entity.OmsCartItem;
import com.javashopping.cart.mapper.OmsCartItemMapper;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartListVo;
import com.javashopping.cart.vo.CartSettlementVo;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.category.service.CategoryService;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final OmsCartItemMapper cartItemMapper;
    private final PmsProductMapper productMapper;
    private final CategoryService categoryService;
    private final CheckedCartService checkedCartService;

    public CartService(
            OmsCartItemMapper cartItemMapper,
            PmsProductMapper productMapper,
            CategoryService categoryService,
            CheckedCartService checkedCartService
    ) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.categoryService = categoryService;
        this.checkedCartService = checkedCartService;
    }

    public CartListVo list() {
        List<CartItemVo> items = checkedCartService.buildItemVos(fetchCurrentUserItems());
        return new CartListVo(items, checkedCartService.buildSummary(items));
    }

    @Transactional
    public CartItemVo addItem(AddCartItemRequest request) {
        validateProductCanAdd(request.productId());
        Long userId = currentUserId();
        OmsCartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getUserId, userId)
                .eq(OmsCartItem::getProductId, request.productId()));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.quantity());
            cartItemMapper.updateById(existing);
            return findItemVo(existing.getId());
        }

        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(request.productId());
        cartItem.setQuantity(request.quantity());
        cartItem.setChecked(1);
        cartItemMapper.insert(cartItem);
        return findItemVo(cartItem.getId());
    }

    public void updateQuantity(Long id, UpdateCartItemQuantityRequest request) {
        OmsCartItem cartItem = getOwnedCartItem(id);
        cartItem.setQuantity(request.quantity());
        cartItemMapper.updateById(cartItem);
    }

    public void updateChecked(Long id, UpdateCartItemCheckedRequest request) {
        OmsCartItem cartItem = getOwnedCartItem(id);
        cartItem.setChecked(Boolean.TRUE.equals(request.checked()) ? 1 : 0);
        cartItemMapper.updateById(cartItem);
    }

    public void deleteItem(Long id) {
        OmsCartItem cartItem = getOwnedCartItem(id);
        cartItemMapper.hardDeleteByIdAndUserId(cartItem.getId(), currentUserId());
    }

    public CartSettlementVo settlement() {
        return checkedCartService.settlement();
    }

    private CartItemVo findItemVo(Long id) {
        return checkedCartService.buildItemVos(List.of(getOwnedCartItem(id))).get(0);
    }

    private List<OmsCartItem> fetchCurrentUserItems() {
        return cartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getUserId, currentUserId())
                .orderByDesc(OmsCartItem::getId));
    }

    private OmsCartItem getOwnedCartItem(Long id) {
        OmsCartItem cartItem = cartItemMapper.selectOne(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getId, id)
                .eq(OmsCartItem::getUserId, currentUserId()));
        if (cartItem == null) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND, "Cart item not found");
        }
        return cartItem;
    }

    private void validateProductCanAdd(Long productId) {
        PmsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found");
        }
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_INVALID, "Product must be on sale");
        }
        if (product.getStock() == null || product.getStock() < 1) {
            throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, "Product stock is not enough");
        }
        categoryService.assertEnabledCategory(product.getCategoryId());
    }

    private Long currentUserId() {
        return SecurityUtils.currentUserId()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
    }
}
