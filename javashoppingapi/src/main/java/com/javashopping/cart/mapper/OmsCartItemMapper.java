package com.javashopping.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javashopping.cart.entity.OmsCartItem;
import java.util.Collection;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OmsCartItemMapper extends BaseMapper<OmsCartItem> {

    @Delete("DELETE FROM oms_cart_item WHERE id = #{id} AND user_id = #{userId}")
    int hardDeleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("""
            <script>
            DELETE FROM oms_cart_item
            WHERE id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">
                #{id}
            </foreach>
            </script>
            """)
    int hardDeleteBatchIds(@Param("ids") Collection<Long> ids);
}
