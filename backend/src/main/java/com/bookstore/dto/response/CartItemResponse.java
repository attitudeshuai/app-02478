package com.bookstore.dto.response;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项响应DTO
 * 用于MPJLambdaWrapper Join查询结果映射
 */
@Data
public class CartItemResponse {
    /** 购物车项ID */
    private Long id;
    
    /** 图书ID */
    private Long bookId;
    
    /** 图书名称（来自book_info表） */
    private String bookName;
    
    /** 作者（来自book_info表） */
    private String author;
    
    /** 单价（来自book_info表） */
    private BigDecimal price;
    
    /** 购买数量 */
    private Integer quantity;
    
    /** 小计金额（计算字段） */
    @TableField(exist = false)
    private BigDecimal subtotal;
    
    /** 封面URL（来自book_info表） */
    private String coverUrl;
    
    /** 库存（来自book_info表） */
    private Integer stock;
    
    /** 图书状态（来自book_info表，用于过滤下架商品） */
    private Integer status;
}
