package com.bookstore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书信息实体
 */
@Data
@TableName("book_info")
public class BookInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String bookName;
    
    private Long categoryId;
    
    private String author;
    
    private BigDecimal price;
    
    private Integer stock;
    
    private String description;
    
    /**
     * 状态：1-上架，0-下架
     */
    private Integer status;
    
    private String coverUrl;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
