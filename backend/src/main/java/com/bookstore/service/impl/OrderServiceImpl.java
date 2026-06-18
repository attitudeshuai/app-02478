package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.request.OrderRequest;
import com.bookstore.dto.response.OrderItemResponse;
import com.bookstore.dto.response.OrderResponse;
import com.bookstore.entity.*;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.*;
import com.bookstore.service.OrderService;
import com.bookstore.utils.OrderNoGenerator;
import com.bookstore.utils.SecurityUtils;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 * 使用MPJLambdaWrapper实现订单与地址、订单项的Join查询
 * 
 * @author bookstore
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderInfoMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ShoppingCartMapper cartMapper;
    private final BookInfoMapper bookMapper;
    private final UserAddressMapper addressMapper;

    /**
     * 创建订单
     * 从购物车生成订单，验证地址所有权、图书状态和库存
     * 
     * @param request 订单请求，包含地址ID
     * @return 订单ID
     * @throws BusinessException 地址不存在、购物车为空、图书下架或库存不足时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证：验证地址属于当前用户
        UserAddress address = addressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getId, request.getAddressId())
                        .eq(UserAddress::getUserId, userId)
        );
        if (address == null) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }
        
        // 使用MPJLambdaWrapper一次性获取购物车和图书信息
        MPJLambdaWrapper<ShoppingCart> cartWrapper = new MPJLambdaWrapper<ShoppingCart>()
                .selectAll(ShoppingCart.class)
                .select(BookInfo::getBookName, BookInfo::getPrice, BookInfo::getStock, BookInfo::getStatus)
                .leftJoin(BookInfo.class, BookInfo::getId, ShoppingCart::getBookId)
                .eq(ShoppingCart::getUserId, userId);
        
        List<Map<String, Object>> cartWithBooks = cartMapper.selectJoinMaps(cartWrapper);
        if (cartWithBooks.isEmpty()) {
            throw new BusinessException(ResultCode.CART_EMPTY);
        }
        
        // 计算总金额并验证库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        List<Long> bookIdsToUpdate = new ArrayList<>();
        Map<Long, Integer> stockDeductions = new java.util.HashMap<>();
        
        for (Map<String, Object> cartBook : cartWithBooks) {
            Long bookId = ((Number) cartBook.get("book_id")).longValue();
            Integer quantity = ((Number) cartBook.get("quantity")).intValue();
            String bookName = (String) cartBook.get("book_name");
            BigDecimal price = new BigDecimal(cartBook.get("price").toString());
            Integer stock = ((Number) cartBook.get("stock")).intValue();
            Integer status = ((Number) cartBook.get("status")).intValue();
            
            // 验证图书状态
            if (status != 1) {
                throw new BusinessException(ResultCode.BOOK_OFF_SHELF);
            }
            // 验证库存
            if (stock < quantity) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH.getCode(), 
                        "图书【" + bookName + "】库存不足");
            }
            
            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);
            
            OrderItem item = new OrderItem();
            item.setBookId(bookId);
            item.setBookName(bookName);
            item.setPrice(price);
            item.setQuantity(quantity);
            orderItems.add(item);
            
            bookIdsToUpdate.add(bookId);
            stockDeductions.put(bookId, quantity);
        }
        
        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(OrderNoGenerator.generate(userId));
        order.setUserId(userId);
        order.setAddressId(request.getAddressId());
        order.setTotalAmount(totalAmount);
        order.setPayStatus(0);
        order.setOrderStatus("待发货");
        orderMapper.insert(order);
        
        // 创建订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        
        // 扣减库存
        for (Long bookId : bookIdsToUpdate) {
            BookInfo book = bookMapper.selectById(bookId);
            book.setStock(book.getStock() - stockDeductions.get(bookId));
            bookMapper.updateById(book);
        }
        
        // 清空购物车
        cartMapper.delete(new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getUserId, userId));
        
        log.info("创建订单成功: orderNo={}, userId={}", order.getOrderNo(), userId);
        return order.getId();
    }

    /**
     * 获取当前用户订单列表
     * 使用MPJLambdaWrapper一次性Join查询订单和地址信息
     * 
     * @param page 页码
     * @param size 每页数量
     * @return 分页订单响应
     */
    @Override
    public IPage<OrderResponse> getMyOrders(Integer page, Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<OrderResponse> pageParam = new Page<>(page, size);
        
        // 使用MPJLambdaWrapper进行Join查询，一次性获取订单和地址信息
        MPJLambdaWrapper<OrderInfo> wrapper = new MPJLambdaWrapper<OrderInfo>()
                .selectAll(OrderInfo.class)
                .select(UserAddress::getRecipient, UserAddress::getPhone, UserAddress::getAddress)
                .leftJoin(UserAddress.class, UserAddress::getId, OrderInfo::getAddressId)
                .eq(OrderInfo::getUserId, userId)
                .orderByDesc(OrderInfo::getCreateTime);
        
        IPage<OrderResponse> orderPage = orderMapper.selectJoinPage(pageParam, OrderResponse.class, wrapper);
        
        // 填充订单项
        fillOrderItems(orderPage.getRecords());
        
        return orderPage;
    }

    /**
     * 获取订单详情
     * 验证订单属于当前用户（资源所有权验证）
     * 
     * @param id 订单ID
     * @return 订单详情响应
     * @throws BusinessException 订单不存在或不属于当前用户时抛出
     */
    @Override
    public OrderResponse getOrderDetail(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 使用MPJLambdaWrapper进行Join查询，同时验证资源所有权
        MPJLambdaWrapper<OrderInfo> wrapper = new MPJLambdaWrapper<OrderInfo>()
                .selectAll(OrderInfo.class)
                .select(UserAddress::getRecipient, UserAddress::getPhone, UserAddress::getAddress)
                .leftJoin(UserAddress.class, UserAddress::getId, OrderInfo::getAddressId)
                .eq(OrderInfo::getId, id)
                .eq(OrderInfo::getUserId, userId);
        
        OrderResponse response = orderMapper.selectJoinOne(OrderResponse.class, wrapper);
        if (response == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        
        // 填充订单项
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
        );
        response.setItems(items.stream().map(this::convertItemToResponse).collect(Collectors.toList()));
        
        return response;
    }

    /**
     * 支付订单
     * 验证订单属于当前用户且未支付
     * 
     * @param id 订单ID
     * @throws BusinessException 订单不存在、不属于当前用户或已支付时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证
        OrderInfo order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getId, id)
                        .eq(OrderInfo::getUserId, userId)
        );
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getPayStatus() == 1) {
            throw new BusinessException(ResultCode.ORDER_ALREADY_PAID);
        }
        
        order.setPayStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        log.info("订单支付成功: orderNo={}", order.getOrderNo());
    }

    /**
     * 获取所有订单列表（管理端）
     * 支持按支付状态和订单状态筛选
     * 
     * @param page 页码
     * @param size 每页数量
     * @param payStatus 支付状态（可选）
     * @param orderStatus 订单状态（可选）
     * @return 分页订单响应
     */
    @Override
    public IPage<OrderResponse> getAdminOrders(Integer page, Integer size, Integer payStatus, String orderStatus) {
        Page<OrderResponse> pageParam = new Page<>(page, size);
        
        // 使用MPJLambdaWrapper进行Join查询
        MPJLambdaWrapper<OrderInfo> wrapper = new MPJLambdaWrapper<OrderInfo>()
                .selectAll(OrderInfo.class)
                .select(UserAddress::getRecipient, UserAddress::getPhone, UserAddress::getAddress)
                .leftJoin(UserAddress.class, UserAddress::getId, OrderInfo::getAddressId)
                .eq(payStatus != null, OrderInfo::getPayStatus, payStatus)
                .eq(StringUtils.hasText(orderStatus), OrderInfo::getOrderStatus, orderStatus)
                .orderByDesc(OrderInfo::getCreateTime);
        
        IPage<OrderResponse> orderPage = orderMapper.selectJoinPage(pageParam, OrderResponse.class, wrapper);
        
        // 填充订单项
        fillOrderItems(orderPage.getRecords());
        
        return orderPage;
    }

    /**
     * 更新订单状态（管理端）
     * 订单状态流转规则：待发货 -> 已发货 -> 已完成
     * 
     * @param id 订单ID
     * @param orderStatus 新订单状态
     * @throws BusinessException 订单不存在、未支付或状态流转不合法时抛出
     */
    @Override
    public void updateOrderStatus(Long id, String orderStatus) {
        OrderInfo order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        
        // 验证订单状态流转合法性
        String currentStatus = order.getOrderStatus();
        if (!isValidStatusTransition(currentStatus, orderStatus)) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR.getCode(),
                    "订单状态不能从【" + currentStatus + "】变更为【" + orderStatus + "】");
        }
        
        // 发货前必须已支付
        if ("已发货".equals(orderStatus) && order.getPayStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR.getCode(), "订单未支付，不能发货");
        }
        
        order.setOrderStatus(orderStatus);
        orderMapper.updateById(order);
        log.info("更新订单状态: orderId={}, {} -> {}", id, currentStatus, orderStatus);
    }
    
    /**
     * 验证订单状态流转是否合法
     * 规则：待发货 -> 已发货 -> 已完成
     * 
     * @param currentStatus 当前状态
     * @param newStatus 目标状态
     * @return 是否合法
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus.equals(newStatus)) {
            return false; // 不能变更为相同状态
        }
        
        return switch (currentStatus) {
            case "待发货" -> "已发货".equals(newStatus);
            case "已发货" -> "已完成".equals(newStatus);
            case "已完成" -> false; // 已完成不能再变更
            default -> false;
        };
    }

    /**
     * 批量填充订单项信息
     * 
     * @param orders 订单列表
     */
    private void fillOrderItems(List<OrderResponse> orders) {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        
        List<Long> orderIds = orders.stream().map(OrderResponse::getId).collect(Collectors.toList());
        
        // 批量查询所有订单项
        Map<Long, List<OrderItem>> itemsMap = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds)
        ).stream().collect(Collectors.groupingBy(OrderItem::getOrderId));
        
        // 填充到各订单
        for (OrderResponse order : orders) {
            List<OrderItem> items = itemsMap.getOrDefault(order.getId(), new ArrayList<>());
            order.setItems(items.stream().map(this::convertItemToResponse).collect(Collectors.toList()));
        }
    }

    /**
     * 转换订单项为响应DTO
     * 
     * @param item 订单项实体
     * @return 订单项响应
     */
    private OrderItemResponse convertItemToResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setBookId(item.getBookId());
        response.setBookName(item.getBookName());
        response.setPrice(item.getPrice());
        response.setQuantity(item.getQuantity());
        response.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        return response;
    }
}
