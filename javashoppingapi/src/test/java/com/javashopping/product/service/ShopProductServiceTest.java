package com.javashopping.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.category.entity.PmsCategory;
import com.javashopping.category.mapper.PmsCategoryMapper;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import com.javashopping.product.vo.ShopProductVo;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShopProductServiceTest {

    @Mock
    private PmsProductMapper productMapper;

    @Mock
    private PmsCategoryMapper categoryMapper;

    @Mock
    private ShopProductDetailCacheService shopProductDetailCacheService;

    private ShopProductService shopProductService;

    @BeforeEach
    void setUp() {
        shopProductService = new ShopProductService(productMapper, categoryMapper, shopProductDetailCacheService);
    }

    @Test
    void shouldReturnCachedProductDetailWithoutQueryingDatabase() {
        ShopProductVo cached = new ShopProductVo(1L, 7L, "手机", "iPhone", "SKU-001", new BigDecimal("6999.00"), 10, "desc");
        when(shopProductDetailCacheService.get(1L))
                .thenReturn(new ShopProductDetailCacheService.CacheLookup(true, cached));

        ShopProductVo result = shopProductService.getById(1L);

        assertSame(cached, result);
        verify(productMapper, never()).selectById(any());
        verify(categoryMapper, never()).selectById(any());
    }

    @Test
    void shouldLoadDatabaseAndWriteCacheWhenProductDetailCacheMisses() {
        when(shopProductDetailCacheService.get(1L))
                .thenReturn(new ShopProductDetailCacheService.CacheLookup(false, null));
        when(productMapper.selectById(1L)).thenReturn(buildProduct("ON_SALE"));
        when(categoryMapper.selectById(7L)).thenReturn(buildCategory("ENABLE"));

        ShopProductVo result = shopProductService.getById(1L);

        assertEquals("iPhone", result.name());
        assertEquals("手机", result.categoryName());
        verify(shopProductDetailCacheService).putProduct(1L, result);
    }

    @Test
    void shouldCacheEmptyValueWhenProductIsNotVisibleInShop() {
        when(shopProductDetailCacheService.get(1L))
                .thenReturn(new ShopProductDetailCacheService.CacheLookup(false, null));
        when(productMapper.selectById(1L)).thenReturn(buildProduct("OFF_SALE"));

        BusinessException exception = assertThrows(BusinessException.class, () -> shopProductService.getById(1L));

        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());
        verify(shopProductDetailCacheService).putEmpty(1L);
        verify(categoryMapper, never()).selectById(any());
    }

    @Test
    void shouldRejectCachedEmptyProductDetail() {
        when(shopProductDetailCacheService.get(1L))
                .thenReturn(new ShopProductDetailCacheService.CacheLookup(true, null));

        BusinessException exception = assertThrows(BusinessException.class, () -> shopProductService.getById(1L));

        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, exception.getErrorCode());
        verify(productMapper, never()).selectById(any());
    }

    private PmsProduct buildProduct(String status) {
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setCategoryId(7L);
        product.setName("iPhone");
        product.setProductSn("SKU-001");
        product.setPrice(new BigDecimal("6999.00"));
        product.setStock(10);
        product.setDescription("desc");
        product.setStatus(status);
        return product;
    }

    private PmsCategory buildCategory(String status) {
        PmsCategory category = new PmsCategory();
        category.setId(7L);
        category.setName("手机");
        category.setStatus(status);
        return category;
    }
}
