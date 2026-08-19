package com.javashopping.report.vo;

public record ProductCategoryReportVo(
        Long categoryId,
        String categoryName,
        long productCount,
        long onSaleCount,
        long totalStock
) {
}
