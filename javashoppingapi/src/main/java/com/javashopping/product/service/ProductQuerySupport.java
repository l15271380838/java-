package com.javashopping.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.product.entity.PmsProduct;
import java.math.BigDecimal;
import org.springframework.util.StringUtils;

/**
 * Keeps filtering and sorting rules in one place so admin and shop lists have
 * the same query contract. Sort fields are whitelisted before they reach SQL.
 */
final class ProductQuerySupport {

    private ProductQuerySupport() {
    }

    static void applyFilters(
            LambdaQueryWrapper<PmsProduct> wrapper,
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minStock,
            Integer maxStock
    ) {
        validateRanges(minPrice, maxPrice, minStock, maxStock);
        if (StringUtils.hasText(keyword)) {
            String normalizedKeyword = keyword.trim();
            wrapper.and(item -> item.like(PmsProduct::getName, normalizedKeyword)
                    .or()
                    .like(PmsProduct::getProductSn, normalizedKeyword));
        }
        if (categoryId != null) {
            wrapper.eq(PmsProduct::getCategoryId, categoryId);
        }
        if (minPrice != null) {
            wrapper.ge(PmsProduct::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(PmsProduct::getPrice, maxPrice);
        }
        if (minStock != null) {
            wrapper.ge(PmsProduct::getStock, minStock);
        }
        if (maxStock != null) {
            wrapper.le(PmsProduct::getStock, maxStock);
        }
    }

    static void validateRanges(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minStock,
            Integer maxStock
    ) {
        if (minPrice != null && minPrice.signum() < 0
                || maxPrice != null && maxPrice.signum() < 0
                || minStock != null && minStock < 0
                || maxStock != null && maxStock < 0) {
            throw new IllegalArgumentException("Product query ranges cannot be negative");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }
        if (minStock != null && maxStock != null && minStock > maxStock) {
            throw new IllegalArgumentException("minStock cannot be greater than maxStock");
        }
    }

    static void applySort(LambdaQueryWrapper<PmsProduct> wrapper, String sortBy, String sortOrder) {
        boolean ascending = "asc".equalsIgnoreCase(sortOrder);
        String normalizedSortBy = StringUtils.hasText(sortBy) ? sortBy.trim() : "id";
        switch (normalizedSortBy) {
            case "price" -> order(wrapper, ascending, PmsProduct::getPrice);
            case "name" -> order(wrapper, ascending, PmsProduct::getName);
            case "stock" -> order(wrapper, ascending, PmsProduct::getStock);
            case "createdAt", "created_at" -> order(wrapper, ascending, PmsProduct::getCreatedAt);
            case "updatedAt", "updated_at" -> order(wrapper, ascending, PmsProduct::getUpdatedAt);
            case "id", "" -> order(wrapper, ascending, PmsProduct::getId);
            default -> throw new IllegalArgumentException("Unsupported product sort field: " + sortBy);
        }
        // A stable tie breaker makes page boundaries deterministic.
        if (!"id".equalsIgnoreCase(normalizedSortBy)) {
            wrapper.orderByDesc(PmsProduct::getId);
        }
    }

    private static <T extends Comparable<T>> void order(
            LambdaQueryWrapper<PmsProduct> wrapper,
            boolean ascending,
            com.baomidou.mybatisplus.core.toolkit.support.SFunction<PmsProduct, T> column
    ) {
        wrapper.orderBy(ascending, true, column);
    }
}
