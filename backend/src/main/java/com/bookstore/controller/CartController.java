package com.bookstore.controller;

import com.bookstore.common.Result;
import com.bookstore.dto.request.CartRequest;
import com.bookstore.dto.request.CartUpdateRequest;
import com.bookstore.dto.response.CartResponse;
import com.bookstore.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车控制器
 * 提供购物车的增删改查功能
 * 
 * 权限说明：
 * - 仅普通用户(ROLE_USER)可访问
 * - 游客(VISITOR)和管理员(ADMIN)无权访问
 * 
 * 安全说明：
 * - 所有操作都包含资源所有权验证，用户只能操作自己的购物车
 * 
 * @author bookstore
 */
@Tag(name = "购物车", description = "购物车管理接口（仅ROLE_USER可访问）")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取购物车列表
     * 返回当前用户的购物车商品列表、总金额、总数量
     */
    @Operation(summary = "购物车列表", description = "获取当前用户的购物车，包含商品详情、总金额、总数量")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限（非USER角色）")
    })
    @GetMapping
    public Result<CartResponse> getCartList() {
        return Result.success(cartService.getCartList());
    }

    /**
     * 添加商品到购物车
     * 如果商品已在购物车中，则增加数量
     */
    @Operation(summary = "添加到购物车", description = "添加商品到购物车，已存在则增加数量")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书不存在或已下架")
    })
    @PostMapping
    public Result<Void> addToCart(@Valid @RequestBody CartRequest request) {
        cartService.addToCart(request);
        return Result.success("添加成功", null);
    }

    /**
     * 修改购物车商品数量
     * 包含资源所有权验证
     */
    @Operation(summary = "修改购物车数量", description = "修改购物车中商品的数量")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "购物车项不存在")
    })
    @PutMapping("/{id}")
    public Result<Void> updateCartItem(
            @Parameter(description = "购物车项ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CartUpdateRequest request) {
        cartService.updateCartItem(id, request);
        return Result.success("修改成功", null);
    }

    /**
     * 删除购物车商品
     * 包含资源所有权验证
     */
    @Operation(summary = "删除购物车项", description = "从购物车中删除指定商品")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "购物车项不存在")
    })
    @DeleteMapping("/{id}")
    public Result<Void> deleteCartItem(
            @Parameter(description = "购物车项ID", required = true) @PathVariable Long id) {
        cartService.deleteCartItem(id);
        return Result.success("删除成功", null);
    }

    /**
     * 清空购物车
     */
    @Operation(summary = "清空购物车", description = "清空当前用户的所有购物车商品")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "清空成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @DeleteMapping
    public Result<Void> clearCart() {
        cartService.clearCart();
        return Result.success("清空成功", null);
    }
}
