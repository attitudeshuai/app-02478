package com.bookstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图书分类实体
 */
@Data
@TableName("book_category")
public class BookCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String categoryName;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
