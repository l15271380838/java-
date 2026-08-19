package com.javashopping.productservice.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javashopping.productservice.category.entity.PmsCategory;
import com.javashopping.productservice.category.mapper.PmsCategoryMapper;
import com.javashopping.productservice.category.vo.CategorySummaryVo;
import com.javashopping.productservice.common.api.PageResponse;
import com.javashopping.productservice.common.enums.ErrorCode;
import com.javashopping.productservice.common.enums.ProductStatusEnum;
import com.javashopping.productservice.common.enums.StatusEnum;
import com.javashopping.productservice.common.exception.BusinessException;
import com.javashopping.productservice.product.dto.ShopProductPageQuery;
import com.javashopping.productservice.product.entity.PmsProduct;
import com.javashopping.productservice.product.mapper.PmsProductMapper;
import com.javashopping.productservice.product.vo.ShopProductVo;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ShopProductService {

    private final PmsProductMapper productMapper;
    private final PmsCategoryMapper categoryMapper;

    public ShopProductService(PmsProductMapper productMapper, PmsCategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    public PageResponse<ShopProductVo> page(ShopProductPageQuery query) {
        List<PmsCategory> enabledCategories = categoryMapper.selectList(new LambdaQueryWrapper<PmsCategory>()
                .eq(PmsCategory::getStatus, StatusEnum.ENABLE.name())
                .orderByAsc(PmsCategory::getSort)
                .orderByDesc(PmsCategory::getId));
        if (enabledCategories.isEmpty()) {
            return new PageResponse<>(List.of(), 0, query.getPageNum(), query.getPageSize());
        }

        Map<Long, String> categoryNameMap = enabledCategories.stream()
                .collect(Collectors.toMap(PmsCategory::getId, PmsCategory::getName));

        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<PmsProduct>()
                .eq(PmsProduct::getStatus, ProductStatusEnum.ON_SALE.name())
                .in(PmsProduct::getCategoryId, categoryNameMap.keySet());
        ProductQuerySupport.applyFilters(
                wrapper,
                query.getKeyword(),
                query.getCategoryId(),
                query.getMinPrice(),
                query.getMaxPrice(),
                query.getMinStock(),
                query.getMaxStock()
        );
        ProductQuerySupport.applySort(wrapper, query.getSortBy(), effectiveSortOrder(query));

        Page<PmsProduct> page = productMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResponse.of(page, page.getRecords().stream()
                .map(product -> new ShopProductVo(
                        product.getId(),
                        product.getCategoryId(),
                        categoryNameMap.get(product.getCategoryId()),
                        product.getName(),
                        product.getProductSn(),
                        product.getPrice(),
                        product.getStock(),
                        product.getDescription()
                ))
                .toList());
    }

    public List<CategorySummaryVo> enabledCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<PmsCategory>()
                        .eq(PmsCategory::getStatus, StatusEnum.ENABLE.name())
                        .orderByAsc(PmsCategory::getSort)
                        .orderByAsc(PmsCategory::getId))
                .stream()
                .map(category -> new CategorySummaryVo(category.getId(), category.getName(), category.getStatus()))
                .toList();
    }

    public ShopProductVo getById(Long id) {
        PmsProduct product = productMapper.selectById(id);
        if (product == null || !ProductStatusEnum.ON_SALE.name().equals(product.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found");
        }
        PmsCategory category = categoryMapper.selectById(product.getCategoryId());
        if (category == null || !StatusEnum.ENABLE.name().equals(category.getStatus())) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found");
        }
        return new ShopProductVo(
                product.getId(),
                product.getCategoryId(),
                category.getName(),
                product.getName(),
                product.getProductSn(),
                product.getPrice(),
                product.getStock(),
                product.getDescription()
        );
    }

    private String effectiveSortOrder(ShopProductPageQuery query) {
        return StringUtils.hasText(query.getSortDirection()) ? query.getSortDirection() : query.getSortOrder();
    }
}
