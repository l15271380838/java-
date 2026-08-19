package com.javashopping.report.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javashopping.category.entity.PmsCategory;
import com.javashopping.category.mapper.PmsCategoryMapper;
import com.javashopping.product.mapper.PmsProductMapper;
import com.javashopping.report.dto.ProductCategoryReportRow;
import com.javashopping.report.dto.ProductReportSummaryRow;
import com.javashopping.report.vo.ProductCategoryReportVo;
import com.javashopping.report.vo.ProductReportVo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ProductReportService {

    private final PmsProductMapper productMapper;
    private final PmsCategoryMapper categoryMapper;

    public ProductReportService(PmsProductMapper productMapper, PmsCategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    public ProductReportVo productReport() {
        ProductReportSummaryRow summary = productMapper.selectProductReportSummary();
        ProductReportSummaryRow safeSummary = summary == null ? new ProductReportSummaryRow() : summary;
        List<ProductCategoryReportRow> rows = productMapper.selectCategoryProductReport();
        List<ProductCategoryReportRow> safeRows = rows == null ? List.of() : rows;
        Map<Long, String> categoryNames = categoryMapper.selectList(new LambdaQueryWrapper<PmsCategory>()
                        .orderByAsc(PmsCategory::getSort)
                        .orderByAsc(PmsCategory::getId))
                .stream()
                .collect(Collectors.toMap(PmsCategory::getId, PmsCategory::getName));

        List<ProductCategoryReportVo> categoryStats = new ArrayList<>();
        for (ProductCategoryReportRow row : safeRows) {
            categoryStats.add(new ProductCategoryReportVo(
                    row.getCategoryId(),
                    categoryNames.getOrDefault(row.getCategoryId(), "未分类"),
                    safe(row.getProductCount()),
                    safe(row.getOnSaleCount()),
                    safe(row.getTotalStock())
            ));
        }
        return new ProductReportVo(
                safe(safeSummary.getTotalProductCount()),
                safe(safeSummary.getOnSaleProductCount()),
                safe(safeSummary.getOffSaleProductCount()),
                safe(safeSummary.getDraftProductCount()),
                safe(safeSummary.getTotalStock()),
                categoryStats
        );
    }

    private long safe(Long value) {
        return value == null ? 0 : value;
    }
}
