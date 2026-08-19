package com.javashopping.productservice.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javashopping.productservice.product.entity.PmsProduct;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PmsProductMapper extends BaseMapper<PmsProduct> {
}
