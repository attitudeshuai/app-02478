package com.bookstore.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BookResponse {
    private Long id;
    private String bookName;
    private Long categoryId;
    private String categoryName;
    private String author;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private Integer status;
    private String coverUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
