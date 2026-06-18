package com.bookstore.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.bookstore.entity.BookCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图书分类Mapper接口
 * 继承MPJBaseMapper以支持MyBatis Plus Join查询
 */
@Mapper
public interface BookCategoryMapper extends MPJBaseMapper<BookCategory> {
}
