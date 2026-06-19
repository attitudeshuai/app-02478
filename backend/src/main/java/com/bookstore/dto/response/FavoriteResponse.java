package com.bookstore.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FavoriteResponse {
    private Long id;
    
    private Long bookId;
    
    private String bookName;
    
    private String author;
    
    private BigDecimal price;
    
    private String coverUrl;
    
    private Integer stock;
    
    private Integer status;
    
    private String categoryName;
    
    private LocalDateTime createTime;
}
