package com.javashopping.category.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.category.dto.CreateCategoryRequest;
import com.javashopping.category.entity.PmsCategory;
import com.javashopping.category.mapper.PmsCategoryMapper;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.mapper.PmsProductMapper;
import com.javashopping.product.service.ShopProductDetailCacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private PmsCategoryMapper categoryMapper;

    @Mock
    private PmsProductMapper productMapper;

    @Mock
    private ShopProductDetailCacheService shopProductDetailCacheService;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void shouldRejectDuplicateCategoryName() {
        when(categoryMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> categoryService.create(new CreateCategoryRequest("手机", 1))
        );

        assertEquals(ErrorCode.CATEGORY_NAME_EXISTS, exception.getErrorCode());
        verify(categoryMapper, never()).insert(any(PmsCategory.class));
    }

    @Test
    void shouldRejectDeletingCategoryInUse() {
        PmsCategory category = new PmsCategory();
        category.setId(1L);
        category.setName("手机");
        category.setStatus("ENABLE");
        when(categoryMapper.selectById(1L)).thenReturn(category);
        when(productMapper.selectCount(any())).thenReturn(2L);

        BusinessException exception = assertThrows(BusinessException.class, () -> categoryService.delete(1L));

        assertEquals(ErrorCode.CATEGORY_IN_USE, exception.getErrorCode());
        verify(categoryMapper, never()).deleteById(any(Long.class));
    }
}
