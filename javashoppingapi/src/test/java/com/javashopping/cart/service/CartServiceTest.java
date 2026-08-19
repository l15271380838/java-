package com.javashopping.cart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.category.service.CategoryService;
import com.javashopping.category.vo.CategorySummaryVo;
import com.javashopping.cart.dto.AddCartItemRequest;
import com.javashopping.cart.dto.UpdateCartItemQuantityRequest;
import com.javashopping.cart.entity.OmsCartItem;
import com.javashopping.cart.mapper.OmsCartItemMapper;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private OmsCartItemMapper cartItemMapper;

    @Mock
    private PmsProductMapper productMapper;

    @Mock
    private CategoryService categoryService;

    private CartService cartService;
    private CheckedCartService checkedCartService;

    @BeforeEach
    void setUp() {
        checkedCartService = new CheckedCartService(cartItemMapper, productMapper, categoryService);
        cartService = new CartService(cartItemMapper, productMapper, categoryService, checkedCartService);
    }

    @Test
    void shouldMergeQuantityWhenAddingSameProductTwice() {
        OmsCartItem existing = buildCartItem(9L, 100L, 1L, 2, 1);
        when(productMapper.selectById(1L)).thenReturn(buildProduct(1L, 7L, "ON_SALE"));
        when(categoryService.assertEnabledCategory(7L)).thenReturn(new CategorySummaryVo(7L, "手机", "ENABLE"));
        when(cartItemMapper.selectOne(any())).thenReturn(existing);
        when(productMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(buildProduct(1L, 7L, "ON_SALE")));
        when(categoryService.findSummaryMap(List.of(7L))).thenReturn(java.util.Map.of(7L, new CategorySummaryVo(7L, "手机", "ENABLE")));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            var result = cartService.addItem(new AddCartItemRequest(1L, 3));

            assertEquals(5, existing.getQuantity());
            assertEquals(5, result.quantity());
            verify(cartItemMapper).updateById(existing);
            verify(cartItemMapper, never()).insert(any(OmsCartItem.class));
        }
    }

    @Test
    void shouldRejectUpdatingQuantityForOtherUsersCartItem() {
        when(cartItemMapper.selectOne(any())).thenReturn(null);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(
                    BusinessException.class,
                    () -> cartService.updateQuantity(9L, new UpdateCartItemQuantityRequest(2))
            );

            assertEquals(ErrorCode.CART_ITEM_NOT_FOUND, exception.getErrorCode());
            verify(cartItemMapper, never()).updateById(any(OmsCartItem.class));
        }
    }

    @Test
    void shouldRejectSettlementWhenNothingIsChecked() {
        when(cartItemMapper.selectList(any())).thenReturn(List.of(buildCartItem(1L, 100L, 1L, 1, 0)));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(BusinessException.class, () -> cartService.settlement());

            assertEquals(ErrorCode.CART_SETTLEMENT_INVALID, exception.getErrorCode());
        }
    }

    @Test
    void shouldRejectSettlementWhenProductIsOffSale() {
        when(cartItemMapper.selectList(any())).thenReturn(List.of(buildCartItem(1L, 100L, 1L, 1, 1)));
        when(productMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(buildProduct(1L, 7L, "OFF_SALE")));
        when(categoryService.findSummaryMap(List.of(7L))).thenReturn(java.util.Map.of(7L, new CategorySummaryVo(7L, "手机", "ENABLE")));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(BusinessException.class, () -> cartService.settlement());

            assertEquals(ErrorCode.CART_SETTLEMENT_INVALID, exception.getErrorCode());
        }
    }

    @Test
    void shouldRejectSettlementWhenCategoryIsDisabled() {
        when(cartItemMapper.selectList(any())).thenReturn(List.of(buildCartItem(1L, 100L, 1L, 1, 1)));
        when(productMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(buildProduct(1L, 7L, "ON_SALE")));
        when(categoryService.findSummaryMap(List.of(7L))).thenReturn(java.util.Map.of(7L, new CategorySummaryVo(7L, "手机", "DISABLE")));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(BusinessException.class, () -> cartService.settlement());

            assertEquals(ErrorCode.CART_SETTLEMENT_INVALID, exception.getErrorCode());
        }
    }

    @Test
    void shouldRejectSettlementWhenQuantityIsInvalid() {
        when(cartItemMapper.selectList(any())).thenReturn(List.of(buildCartItem(1L, 100L, 1L, 0, 1)));
        when(productMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(buildProduct(1L, 7L, "ON_SALE")));
        when(categoryService.findSummaryMap(List.of(7L))).thenReturn(java.util.Map.of(7L, new CategorySummaryVo(7L, "手机", "ENABLE")));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(BusinessException.class, () -> cartService.settlement());

            assertEquals(ErrorCode.CART_SETTLEMENT_INVALID, exception.getErrorCode());
        }
    }

    @Test
    void shouldHardDeleteOwnedCartItem() {
        OmsCartItem cartItem = buildCartItem(9L, 100L, 1L, 1, 1);
        when(cartItemMapper.selectOne(any())).thenReturn(cartItem);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            cartService.deleteItem(9L);

            verify(cartItemMapper).hardDeleteByIdAndUserId(9L, 100L);
            verify(cartItemMapper, never()).deleteById(9L);
        }
    }

    private OmsCartItem buildCartItem(Long id, Long userId, Long productId, Integer quantity, Integer checked) {
        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setId(id);
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setQuantity(quantity);
        cartItem.setChecked(checked);
        return cartItem;
    }

    private PmsProduct buildProduct(Long id, Long categoryId, String status) {
        PmsProduct product = new PmsProduct();
        product.setId(id);
        product.setCategoryId(categoryId);
        product.setName("iPhone");
        product.setProductSn("SKU-001");
        product.setPrice(new BigDecimal("6999.00"));
        product.setStock(10);
        product.setStatus(status);
        return product;
    }
}
