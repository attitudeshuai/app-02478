package com.bookstore.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private Integer payStatus;
    private String orderStatus;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
    
    // 地址信息
    private String recipient;
    private String phone;
    private String address;
    
    // 订单项
    private List<OrderItemResponse> items;
}
