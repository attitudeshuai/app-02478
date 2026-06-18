package com.bookstore.controller;

import com.bookstore.common.PageResult;
import com.bookstore.common.Result;
import com.bookstore.dto.request.OrderRequest;
import com.bookstore.dto.response.OrderResponse;
import com.bookstore.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单控制器
 * 提供用户订单的创建、查询、支付功能
 * 
 * 权限说明：
 * - 仅普通用户(ROLE_USER)可访问
 * - 游客(VISITOR)和管理员(ADMIN)无权访问
 * 
 * 安全说明：
 * - 所有操作都包含资源所有权验证，用户只能操作自己的订单
 * 
 * @author bookstore
 */
@Tag(name = "订单管理", description = "用户订单接口（仅ROLE_USER可访问）")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     * 从购物车生成订单，验证地址、库存等
     */
    @Operation(summary = "创建订单", description = "从购物车创建订单，需指定收货地址")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "下单成功，返回订单ID"),
            @ApiResponse(responseCode = "400", description = "参数错误或购物车为空"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "地址不存在"),
            @ApiResponse(responseCode = "500", description = "库存不足或图书已下架")
    })
    @PostMapping
    public Result<Map<String, Long>> createOrder(@Valid @RequestBody OrderRequest request) {
        Long orderId = orderService.createOrder(request);
        return Result.success("下单成功", Map.of("orderId", orderId));
    }

    /**
     * 获取我的订单列表
     * 分页返回当前用户的订单
     */
    @Operation(summary = "我的订单列表", description = "分页获取当前用户的订单列表")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping
    public Result<PageResult<OrderResponse>> getMyOrders(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(PageResult.of(orderService.getMyOrders(page, size)));
    }

    /**
     * 获取订单详情
     * 包含资源所有权验证
     */
    @Operation(summary = "订单详情", description = "获取指定订单的详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "订单不存在")
    })
    @GetMapping("/{id}")
    public Result<OrderResponse> getOrderDetail(
            @Parameter(description = "订单ID", required = true) @PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    /**
     * 模拟支付订单
     * 包含资源所有权验证，验证订单未支付
     */
    @Operation(summary = "模拟支付", description = "模拟支付订单，将订单状态改为已支付")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "支付成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "订单不存在"),
            @ApiResponse(responseCode = "400", description = "订单已支付")
    })
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(
            @Parameter(description = "订单ID", required = true) @PathVariable Long id) {
        orderService.payOrder(id);
        return Result.success("支付成功", null);
    }
}
