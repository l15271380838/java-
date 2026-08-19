package com.javashopping.report.dto;

public class ProductCategoryReportRow {

    private Long categoryId;
    private Long productCount;
    private Long onSaleCount;
    private Long totalStock;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getProductCount() {
        return productCount;
    }

    public void setProductCount(Long productCount) {
        this.productCount = productCount;
    }

    public Long getOnSaleCount() {
        return onSaleCount;
    }

    public void setOnSaleCount(Long onSaleCount) {
        this.onSaleCount = onSaleCount;
    }

    public Long getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Long totalStock) {
        this.totalStock = totalStock;
    }
}
