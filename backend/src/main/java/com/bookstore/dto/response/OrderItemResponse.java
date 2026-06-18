package com.bookstore.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemResponse {
    private Long id;
    private Long bookId;
    private String bookName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
