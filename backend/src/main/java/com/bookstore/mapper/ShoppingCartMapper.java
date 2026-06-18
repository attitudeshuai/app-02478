package com.bookstore.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.bookstore.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 * 继承MPJBaseMapper以支持MyBatis Plus Join查询
 */
@Mapper
public interface ShoppingCartMapper extends MPJBaseMapper<ShoppingCart> {
}
