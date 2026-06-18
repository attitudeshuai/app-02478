package com.bookstore.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.bookstore.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单信息Mapper接口
 * 继承MPJBaseMapper以支持MyBatis Plus Join查询
 */
@Mapper
public interface OrderInfoMapper extends MPJBaseMapper<OrderInfo> {
}
