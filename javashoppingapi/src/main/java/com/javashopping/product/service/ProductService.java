package com.javashopping.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.javashopping.category.service.CategoryService;
import com.javashopping.category.vo.CategorySummaryVo;
import com.javashopping.common.api.PageResponse;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.enums.ProductStatusEnum;
import com.javashopping.common.exception.BusinessException;
import com.javashopping.product.dto.CreateProductRequest;
import com.javashopping.product.dto.ProductPageQuery;
import com.javashopping.product.dto.UpdateProductRequest;
import com.javashopping.product.dto.UpdateProductStatusRequest;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.product.mapper.PmsProductMapper;
import com.javashopping.product.vo.ProductVo;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductService {

    private final PmsProductMapper productMapper;
    private final CategoryService categoryService;
    private final ShopProductDetailCacheService shopProductDetailCacheService;

    public ProductService(
            PmsProductMapper productMapper,
            CategoryService categoryService,
            ShopProductDetailCacheService shopProductDetailCacheService
    ) {
        this.productMapper = productMapper;
        this.categoryService = categoryService;
        this.shopProductDetailCacheService = shopProductDetailCacheService;
    }

    public ProductVo create(CreateProductRequest request) {
        assertProductSnUnique(request.productSn(), null);
        categoryService.assertEnabledCategory(request.categoryId());
        PmsProduct product = new PmsProduct();
        product.setCategoryId(request.categoryId());
        product.setName(request.name().trim());
        product.setProductSn(normalizeProductSn(request.productSn()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setDescription(normalizeDescription(request.description()));
        product.setStatus(ProductStatusEnum.DRAFT.name());
        productMapper.insert(product);
        shopProductDetailCacheService.evict(product.getId());
        return getById(product.getId());
    }

    public PageResponse<ProductVo> page(ProductPageQuery query) {
        LambdaQueryWrapper<PmsProduct> wrapper = buildQueryWrapper(query);
        Page<PmsProduct> page = productMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        Map<Long, CategorySummaryVo> categoryMap = categoryService.findSummaryMap(
                page.getRecords().stream().map(PmsProduct::getCategoryId).distinct().toList()
        );
        return PageResponse.of(page, page.getRecords().stream()
                .map(product -> toVo(product, categoryMap.get(product.getCategoryId())))
                .toList());
    }

    public byte[] export(ProductPageQuery query) {
        List<PmsProduct> products = productMapper.selectList(buildQueryWrapper(query).last("LIMIT 10000"));
        Map<Long, CategorySummaryVo> categoryMap = categoryService.findSummaryMap(
                products.stream().map(PmsProduct::getCategoryId).distinct().toList()
        );
        StringBuilder csv = new StringBuilder("id,name,productSn,categoryName,price,stock,status,createdAt\n");
        products.forEach(product -> {
            ProductVo vo = toVo(product, categoryMap.get(product.getCategoryId()));
            csv.append(csvCell(vo.id()))
                    .append(',').append(csvCell(vo.name()))
                    .append(',').append(csvCell(vo.productSn()))
                    .append(',').append(csvCell(vo.categoryName()))
                    .append(',').append(csvCell(vo.price()))
                    .append(',').append(csvCell(vo.stock()))
                    .append(',').append(csvCell(vo.status()))
                    .append(',').append(csvCell(vo.createdAt()))
                    .append('\n');
        });
        return ("\uFEFF" + csv).getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public ProductVo getById(Long id) {
        PmsProduct product = getProductEntity(id);
        Map<Long, CategorySummaryVo> categoryMap = categoryService.findSummaryMap(List.of(product.getCategoryId()));
        return toVo(product, categoryMap.get(product.getCategoryId()));
    }

    public ProductVo update(Long id, UpdateProductRequest request) {
        PmsProduct product = getProductEntity(id);
        assertProductSnUnique(request.productSn(), id);
        categoryService.assertEnabledCategory(request.categoryId());

        PmsProduct candidate = copyForValidation(product, request);
        ProductStatusEnum targetStatus = ProductStatusEnum.fromCode(request.status());
        validateStatusTransition(product, candidate, targetStatus);

        product.setCategoryId(candidate.getCategoryId());
        product.setName(candidate.getName());
        product.setProductSn(candidate.getProductSn());
        product.setPrice(candidate.getPrice());
        product.setStock(candidate.getStock());
        product.setDescription(candidate.getDescription());
        product.setStatus(targetStatus.name());
        productMapper.updateById(product);
        shopProductDetailCacheService.evict(id);
        return getById(id);
    }

    public void updateStatus(Long id, UpdateProductStatusRequest request) {
        PmsProduct product = getProductEntity(id);
        ProductStatusEnum targetStatus = ProductStatusEnum.fromCode(request.status());
        validateStatusTransition(product, product, targetStatus);
        product.setStatus(targetStatus.name());
        productMapper.updateById(product);
        shopProductDetailCacheService.evict(id);
    }

    public void delete(Long id) {
        getProductEntity(id);
        productMapper.deleteById(id);
        shopProductDetailCacheService.evict(id);
    }

    private void assertProductSnUnique(String productSn, Long excludeId) {
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<PmsProduct>()
                .eq(PmsProduct::getProductSn, normalizeProductSn(productSn));
        if (excludeId != null) {
            wrapper.ne(PmsProduct::getId, excludeId);
        }
        Long count = productMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.PRODUCT_SN_EXISTS, "Product code already exists");
        }
    }

    private PmsProduct getProductEntity(Long id) {
        PmsProduct product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found");
        }
        return product;
    }

    private void validateStatusTransition(PmsProduct current, PmsProduct candidate, ProductStatusEnum targetStatus) {
        ProductStatusEnum currentStatus = ProductStatusEnum.fromCode(current.getStatus());
        if (!currentStatus.canTransferTo(targetStatus)) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_INVALID, "Invalid product status transition");
        }
        if (targetStatus == ProductStatusEnum.ON_SALE) {
            ensureOnSaleReady(candidate);
        }
    }

    private void ensureOnSaleReady(PmsProduct product) {
        categoryService.assertEnabledCategory(product.getCategoryId());
        if (!StringUtils.hasText(product.getName()) || !StringUtils.hasText(product.getProductSn())) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_INVALID, "Product must have name and code before on sale");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_INVALID, "Product price must be greater than 0 before on sale");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_INVALID, "Product stock must be greater than or equal to 0 before on sale");
        }
    }

    private PmsProduct copyForValidation(PmsProduct source, UpdateProductRequest request) {
        PmsProduct product = new PmsProduct();
        product.setId(source.getId());
        product.setCategoryId(request.categoryId());
        product.setName(request.name().trim());
        product.setProductSn(normalizeProductSn(request.productSn()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setDescription(normalizeDescription(request.description()));
        product.setStatus(request.status());
        return product;
    }

    private ProductVo toVo(PmsProduct product, CategorySummaryVo categorySummaryVo) {
        return new ProductVo(
                product.getId(),
                product.getCategoryId(),
                categorySummaryVo == null ? null : categorySummaryVo.name(),
                product.getName(),
                product.getProductSn(),
                product.getPrice(),
                product.getStock(),
                product.getDescription(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    private String normalizeProductSn(String productSn) {
        return productSn.trim().toUpperCase();
    }

    private String normalizeDescription(String description) {
        return StringUtils.hasText(description) ? description.trim() : null;
    }

    private LambdaQueryWrapper<PmsProduct> buildQueryWrapper(ProductPageQuery query) {
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<>();
        ProductQuerySupport.applyFilters(
                wrapper,
                query.getKeyword(),
                query.getCategoryId(),
                query.getMinPrice(),
                query.getMaxPrice(),
                query.getMinStock(),
                query.getMaxStock()
        );
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(PmsProduct::getStatus, ProductStatusEnum.fromCode(query.getStatus()).name());
        }
        ProductQuerySupport.applySort(wrapper, query.getSortBy(), effectiveSortOrder(query));
        return wrapper;
    }

    private String effectiveSortOrder(ProductPageQuery query) {
        return StringUtils.hasText(query.getSortDirection()) ? query.getSortDirection() : query.getSortOrder();
    }

    private String csvCell(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
