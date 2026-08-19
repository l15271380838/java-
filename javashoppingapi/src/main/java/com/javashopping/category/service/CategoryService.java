package com.javashopping.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javashopping.category.dto.CategoryPageQuery;
import com.javashopping.category.dto.CreateCategoryRequest;
import com.javashopping.category.dto.UpdateCategoryRequest;
import com.javashopping.category.dto.UpdateCategoryStatusRequest;
import com.javashopping.category.entity.PmsCategory;
import com.javashopping.category.mapper.PmsCategoryMapper;
import com.javashopping.category.vo.CategorySummaryVo;
import com.javashopping.category.vo.CategoryVo;
import com.javashopping.common.api.PageResponse;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.StatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import com.javashopping.product.service.ShopProductDetailCacheService;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CategoryService {

    private final PmsCategoryMapper categoryMapper;
    private final PmsProductMapper productMapper;
    private final ShopProductDetailCacheService shopProductDetailCacheService;

    public CategoryService(
            PmsCategoryMapper categoryMapper,
            PmsProductMapper productMapper,
            ShopProductDetailCacheService shopProductDetailCacheService
    ) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.shopProductDetailCacheService = shopProductDetailCacheService;
    }

    public CategoryVo create(CreateCategoryRequest request) {
        assertCategoryNameUnique(request.name(), null);
        PmsCategory category = new PmsCategory();
        category.setName(request.name().trim());
        category.setSort(normalizeSort(request.sort()));
        category.setStatus(StatusEnum.ENABLE.name());
        categoryMapper.insert(category);
        shopProductDetailCacheService.evictAll();
        return toVo(category);
    }

    public PageResponse<CategoryVo> page(CategoryPageQuery query) {
        LambdaQueryWrapper<PmsCategory> wrapper = new LambdaQueryWrapper<PmsCategory>()
                .orderByAsc(PmsCategory::getSort)
                .orderByDesc(PmsCategory::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(PmsCategory::getName, query.getKeyword().trim());
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(PmsCategory::getStatus, StatusEnum.fromCode(query.getStatus()).name());
        }
        Page<PmsCategory> page = categoryMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResponse.of(page, page.getRecords().stream().map(this::toVo).toList());
    }

    public CategoryVo getById(Long id) {
        return toVo(getCategoryEntity(id));
    }

    public CategoryVo update(Long id, UpdateCategoryRequest request) {
        PmsCategory category = getCategoryEntity(id);
        assertCategoryNameUnique(request.name(), id);
        category.setName(request.name().trim());
        category.setSort(normalizeSort(request.sort()));
        categoryMapper.updateById(category);
        shopProductDetailCacheService.evictAll();
        return getById(id);
    }

    public void updateStatus(Long id, UpdateCategoryStatusRequest request) {
        PmsCategory category = getCategoryEntity(id);
        category.setStatus(StatusEnum.fromCode(request.status()).name());
        categoryMapper.updateById(category);
        shopProductDetailCacheService.evictAll();
    }

    public void delete(Long id) {
        getCategoryEntity(id);
        Long productCount = productMapper.selectCount(new LambdaQueryWrapper<PmsProduct>()
                .eq(PmsProduct::getCategoryId, id));
        if (productCount != null && productCount > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_IN_USE, "Category is already used by products");
        }
        categoryMapper.deleteById(id);
        shopProductDetailCacheService.evictAll();
    }

    public CategorySummaryVo assertEnabledCategory(Long categoryId) {
        PmsCategory category = getCategoryEntity(categoryId);
        if (StatusEnum.fromCode(category.getStatus()) != StatusEnum.ENABLE) {
            throw new BusinessException(ErrorCode.CATEGORY_DISABLED, "Category is disabled");
        }
        return toSummary(category);
    }

    public Map<Long, CategorySummaryVo> findSummaryMap(Collection<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return categoryMapper.selectBatchIds(categoryIds).stream()
                .filter(category -> category != null)
                .collect(Collectors.toMap(PmsCategory::getId, this::toSummary));
    }

    private void assertCategoryNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<PmsCategory> wrapper = new LambdaQueryWrapper<PmsCategory>()
                .eq(PmsCategory::getName, name.trim());
        if (excludeId != null) {
            wrapper.ne(PmsCategory::getId, excludeId);
        }
        Long count = categoryMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.CATEGORY_NAME_EXISTS, "Category name already exists");
        }
    }

    private PmsCategory getCategoryEntity(Long id) {
        PmsCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found");
        }
        return category;
    }

    private int normalizeSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private CategoryVo toVo(PmsCategory category) {
        return new CategoryVo(
                category.getId(),
                category.getName(),
                category.getStatus(),
                category.getSort(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    private CategorySummaryVo toSummary(PmsCategory category) {
        return new CategorySummaryVo(category.getId(), category.getName(), category.getStatus());
    }
}
