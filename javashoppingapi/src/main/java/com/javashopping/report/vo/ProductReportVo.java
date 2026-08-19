package com.javashopping.report.vo;

import java.util.List;

public record ProductReportVo(
        long totalProductCount,
        long onSaleProductCount,
        long offSaleProductCount,
        long draftProductCount,
        long totalStock,
        List<ProductCategoryReportVo> categoryStats
) {
}
