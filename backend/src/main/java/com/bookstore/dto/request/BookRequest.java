package com.bookstore.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookRequest {
    @NotBlank(message = "图书名称不能为空")
    @Size(max = 100, message = "图书名称最多100个字符")
    private String bookName;
    
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
    
    @Size(max = 50, message = "作者名最多50个字符")
    private String author;
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock = 0;
    
    private String description;
    
    private String coverUrl;
}
