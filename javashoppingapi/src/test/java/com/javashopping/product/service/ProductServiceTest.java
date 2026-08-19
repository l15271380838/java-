package com.javashopping.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.category.service.CategoryService;
import com.javashopping.category.vo.CategorySummaryVo;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.dto.CreateProductRequest;
import com.javashopping.product.dto.UpdateProductStatusRequest;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private PmsProductMapper productMapper;

    @Mock
    private CategoryService categoryService;

    @Mock
    private ShopProductDetailCacheService shopProductDetailCacheService;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldRejectDuplicateProductSn() {
        when(productMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.create(new CreateProductRequest(1L, "iPhone", "SKU-001", new BigDecimal("10.00"), 10, "desc"))
        );

        assertEquals(ErrorCode.PRODUCT_SN_EXISTS, exception.getErrorCode());
        verify(categoryService, never()).assertEnabledCategory(any());
    }

    @Test
    void shouldRejectUsingDisabledCategoryWhenCreate() {
        when(productMapper.selectCount(any())).thenReturn(0L);
        when(categoryService.assertEnabledCategory(1L))
                .thenThrow(new BusinessException(ErrorCode.CATEGORY_DISABLED, "Category is disabled"));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.create(new CreateProductRequest(1L, "iPhone", "SKU-001", new BigDecimal("10.00"), 10, "desc"))
        );

        assertEquals(ErrorCode.CATEGORY_DISABLED, exception.getErrorCode());
        verify(productMapper, never()).insert(any(PmsProduct.class));
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setCategoryId(1L);
        product.setName("iPhone");
        product.setProductSn("SKU-001");
        product.setPrice(new BigDecimal("10.00"));
        product.setStock(10);
        product.setStatus("DRAFT");
        when(productMapper.selectById(1L)).thenReturn(product);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.updateStatus(1L, new UpdateProductStatusRequest("OFF_SALE"))
        );

        assertEquals(ErrorCode.PRODUCT_STATUS_INVALID, exception.getErrorCode());
        verify(productMapper, never()).updateById(any(PmsProduct.class));
    }

    @Test
    void shouldAllowDraftToOnSaleWhenProductIsReady() {
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setCategoryId(1L);
        product.setName("iPhone");
        product.setProductSn("SKU-001");
        product.setPrice(new BigDecimal("10.00"));
        product.setStock(10);
        product.setStatus("DRAFT");
        when(productMapper.selectById(1L)).thenReturn(product);
        when(categoryService.assertEnabledCategory(1L)).thenReturn(new CategorySummaryVo(1L, "手机", "ENABLE"));

        productService.updateStatus(1L, new UpdateProductStatusRequest("ON_SALE"));

        verify(productMapper).updateById(any(PmsProduct.class));
        verify(shopProductDetailCacheService).evict(1L);
    }
}
