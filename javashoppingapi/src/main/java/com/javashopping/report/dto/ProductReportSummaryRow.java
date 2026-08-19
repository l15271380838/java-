package com.javashopping.report.dto;

public class ProductReportSummaryRow {

    private Long totalProductCount;
    private Long onSaleProductCount;
    private Long offSaleProductCount;
    private Long draftProductCount;
    private Long totalStock;

    public Long getTotalProductCount() {
        return totalProductCount;
    }

    public void setTotalProductCount(Long totalProductCount) {
        this.totalProductCount = totalProductCount;
    }

    public Long getOnSaleProductCount() {
        return onSaleProductCount;
    }

    public void setOnSaleProductCount(Long onSaleProductCount) {
        this.onSaleProductCount = onSaleProductCount;
    }

    public Long getOffSaleProductCount() {
        return offSaleProductCount;
    }

    public void setOffSaleProductCount(Long offSaleProductCount) {
        this.offSaleProductCount = offSaleProductCount;
    }

    public Long getDraftProductCount() {
        return draftProductCount;
    }

    public void setDraftProductCount(Long draftProductCount) {
        this.draftProductCount = draftProductCount;
    }

    public Long getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Long totalStock) {
        this.totalStock = totalStock;
    }
}
