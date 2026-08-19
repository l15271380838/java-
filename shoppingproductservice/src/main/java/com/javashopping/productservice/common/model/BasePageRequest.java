package com.javashopping.productservice.common.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class BasePageRequest {

    @Min(1)
    private long pageNum = 1;

    @Min(1)
    @Max(200)
    private long pageSize = 10;

    public long getPageNum() {
        return pageNum;
    }

    public void setPageNum(long pageNum) {
        this.pageNum = pageNum;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }
}
