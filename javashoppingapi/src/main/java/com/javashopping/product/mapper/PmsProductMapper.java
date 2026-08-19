package com.javashopping.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javashopping.product.entity.PmsProduct;
import com.javashopping.report.dto.ProductCategoryReportRow;
import com.javashopping.report.dto.ProductReportSummaryRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface PmsProductMapper extends BaseMapper<PmsProduct> {

    @Select("""
            SELECT COUNT(*) AS totalProductCount,
                   COALESCE(SUM(CASE WHEN status = 'ON_SALE' THEN 1 ELSE 0 END), 0) AS onSaleProductCount,
                   COALESCE(SUM(CASE WHEN status = 'OFF_SALE' THEN 1 ELSE 0 END), 0) AS offSaleProductCount,
                   COALESCE(SUM(CASE WHEN status = 'DRAFT' THEN 1 ELSE 0 END), 0) AS draftProductCount,
                   COALESCE(SUM(stock), 0) AS totalStock
            FROM pms_product
            WHERE deleted = 0
            """)
    ProductReportSummaryRow selectProductReportSummary();

    @Select("""
            SELECT category_id AS categoryId,
                   COUNT(*) AS productCount,
                   COALESCE(SUM(CASE WHEN status = 'ON_SALE' THEN 1 ELSE 0 END), 0) AS onSaleCount,
                   COALESCE(SUM(stock), 0) AS totalStock
            FROM pms_product
            WHERE deleted = 0
            GROUP BY category_id
            ORDER BY productCount DESC, category_id ASC
            """)
    List<ProductCategoryReportRow> selectCategoryProductReport();

    @Update("""
            UPDATE pms_product
            SET stock = stock - #{quantity}, updated_at = NOW()
            WHERE id = #{productId}
              AND deleted = 0
              AND stock >= #{quantity}
            """)
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Update("""
            UPDATE pms_product
            SET stock = stock + #{quantity}, updated_at = NOW()
            WHERE id = #{productId}
              AND deleted = 0
            """)
    int rollbackStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
