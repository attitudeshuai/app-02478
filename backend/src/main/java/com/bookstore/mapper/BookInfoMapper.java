package com.bookstore.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.bookstore.entity.BookInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图书信息Mapper接口
 * 继承MPJBaseMapper以支持MyBatis Plus Join查询
 */
@Mapper
public interface BookInfoMapper extends MPJBaseMapper<BookInfo> {
}
