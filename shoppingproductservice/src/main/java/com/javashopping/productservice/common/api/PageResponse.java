package com.javashopping.productservice.common.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

public record PageResponse<T>(List<T> list, long total, long pageNum, long pageSize) {

    public static <T> PageResponse<T> of(Page<?> page, List<T> list) {
        return new PageResponse<>(list, page.getTotal(), page.getCurrent(), page.getSize());
    }
}
