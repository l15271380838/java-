package com.javashopping.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.cart.entity.OmsCartItem;
import com.javashopping.cart.mapper.OmsCartItemMapper;
import com.javashopping.cart.vo.CartItemVo;
import com.javashopping.cart.vo.CartSettlementVo;
import com.javashopping.cart.vo.CartSummaryVo;
import com.javashopping.category.service.CategoryService;
import com.javashopping.category.vo.CategorySummaryVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CheckedCartService {

    private static final String INVALID_PRODUCT_NOT_FOUND = "商品不存在";
    private static final String INVALID_PRODUCT_OFF_SALE = "商品未上架";
    private static final String INVALID_CATEGORY_NOT_FOUND = "商品分类不存在";
    private static final String INVALID_CATEGORY_DISABLED = "商品分类已禁用";
    private static final String INVALID_QUANTITY = "购物车数量非法";
    private static final String INVALID_STOCK = "商品库存不足";

    private final OmsCartItemMapper cartItemMapper;
    private final PmsProductMapper productMapper;
    private final CategoryService categoryService;

    public CheckedCartService(
            OmsCartItemMapper cartItemMapper,
            PmsProductMapper productMapper,
            CategoryService categoryService
    ) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.categoryService = categoryService;
    }

    public CartSettlementVo settlement() {
        CheckedCartSnapshot snapshot = getCheckedSnapshotForCurrentUser();
        return new CartSettlementVo(snapshot.items(), snapshot.summary());
    }

    public CheckedCartSnapshot getCheckedSnapshotForCurrentUser() {
        List<OmsCartItem> checkedItems = cartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>()
                        .eq(OmsCartItem::getUserId, currentUserId())
                        .eq(OmsCartItem::getChecked, 1)
                        .orderByDesc(OmsCartItem::getId))
                .stream()
                .toList();
        if (checkedItems.isEmpty()) {
            throw new BusinessException(ErrorCode.CART_SETTLEMENT_INVALID, "No checked cart items");
        }

        List<CartItemVo> itemVos = buildItemVos(checkedItems);
        boolean hasInvalidItem = itemVos.stream().anyMatch(Predicate.not(CartItemVo::available));
        if (hasInvalidItem) {
            throw new BusinessException(ErrorCode.CART_SETTLEMENT_INVALID, "Checked cart items contain invalid products");
        }
        boolean hasInvalidQuantity = checkedItems.stream().anyMatch(item -> item.getQuantity() == null || item.getQuantity() <= 0);
        if (hasInvalidQuantity) {
            throw new BusinessException(ErrorCode.CART_SETTLEMENT_INVALID, "Checked cart items contain invalid quantity");
        }

        return new CheckedCartSnapshot(checkedItems, itemVos, buildSummary(itemVos));
    }

    public List<CartItemVo> buildItemVos(List<OmsCartItem> items) {
        if (items.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, PmsProduct> productMap = productMapper.selectBatchIds(items.stream()
                        .map(OmsCartItem::getProductId)
                        .distinct()
                        .toList())
                .stream()
                .filter(product -> product != null)
                .collect(Collectors.toMap(PmsProduct::getId, product -> product));

        Map<Long, CategorySummaryVo> categoryMap = categoryService.findSummaryMap(productMap.values().stream()
                .map(PmsProduct::getCategoryId)
                .distinct()
                .toList());

        return items.stream()
                .map(item -> toVo(item, productMap.get(item.getProductId()), categoryMap))
                .toList();
    }

    public CartSummaryVo buildSummary(List<CartItemVo> items) {
        int totalQuantity = items.stream()
                .map(CartItemVo::quantity)
                .filter(quantity -> quantity != null && quantity > 0)
                .mapToInt(Integer::intValue)
                .sum();
        int checkedQuantity = items.stream()
                .filter(CartItemVo::checked)
                .map(CartItemVo::quantity)
                .filter(quantity -> quantity != null && quantity > 0)
                .mapToInt(Integer::intValue)
                .sum();
        BigDecimal totalAmount = items.stream()
                .map(CartItemVo::subtotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal checkedAmount = items.stream()
                .filter(CartItemVo::checked)
                .map(CartItemVo::subtotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartSummaryVo(totalQuantity, checkedQuantity, totalAmount, checkedAmount);
    }

    private CartItemVo toVo(OmsCartItem item, PmsProduct product, Map<Long, CategorySummaryVo> categoryMap) {
        Long categoryId = product == null ? null : product.getCategoryId();
        CategorySummaryVo category = categoryId == null ? null : categoryMap.get(categoryId);
        BigDecimal price = product == null || product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
        boolean available = true;
        String invalidReason = null;

        if (item.getQuantity() == null || item.getQuantity() <= 0) {
            available = false;
            invalidReason = INVALID_QUANTITY;
        } else if (product == null) {
            available = false;
            invalidReason = INVALID_PRODUCT_NOT_FOUND;
        } else if (!"ON_SALE".equals(product.getStatus())) {
            available = false;
            invalidReason = INVALID_PRODUCT_OFF_SALE;
        } else if (category == null) {
            available = false;
            invalidReason = INVALID_CATEGORY_NOT_FOUND;
        } else if (!"ENABLE".equals(category.status())) {
            available = false;
            invalidReason = INVALID_CATEGORY_DISABLED;
        } else if (product.getStock() == null || product.getStock() < item.getQuantity()) {
            available = false;
            invalidReason = INVALID_STOCK;
        }

        int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
        return new CartItemVo(
                item.getId(),
                item.getProductId(),
                categoryId,
                product == null ? null : product.getName(),
                product == null ? null : product.getProductSn(),
                category == null ? null : category.name(),
                price,
                quantity,
                item.getChecked() != null && item.getChecked() == 1,
                product == null ? null : product.getStatus(),
                category == null ? null : category.status(),
                available,
                invalidReason,
                price.multiply(BigDecimal.valueOf(quantity))
        );
    }

    private Long currentUserId() {
        return SecurityUtils.currentUserId()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
    }
}
