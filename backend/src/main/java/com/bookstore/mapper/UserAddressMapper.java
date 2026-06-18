package com.bookstore.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.bookstore.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户地址Mapper接口
 * 继承MPJBaseMapper以支持MyBatis Plus Join查询
 */
@Mapper
public interface UserAddressMapper extends MPJBaseMapper<UserAddress> {
}
