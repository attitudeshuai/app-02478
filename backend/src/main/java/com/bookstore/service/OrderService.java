package com.bookstore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.dto.request.OrderRequest;
import com.bookstore.dto.response.OrderResponse;

public interface OrderService {
    Long createOrder(OrderRequest request);
    IPage<OrderResponse> getMyOrders(Integer page, Integer size);
    OrderResponse getOrderDetail(Long id);
    void payOrder(Long id);
    
    // 管理端
    IPage<OrderResponse> getAdminOrders(Integer page, Integer size, Integer payStatus, String orderStatus);
    void updateOrderStatus(Long id, String orderStatus);
}
