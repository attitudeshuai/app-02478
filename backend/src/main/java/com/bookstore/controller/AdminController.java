package com.bookstore.controller;

import com.bookstore.common.PageResult;
import com.bookstore.common.Result;
import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.request.CategoryRequest;
import com.bookstore.dto.request.OrderStatusRequest;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.dto.response.OrderResponse;
import com.bookstore.dto.response.UserInfoResponse;
import com.bookstore.entity.BookCategory;
import com.bookstore.service.BookService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 后台管理控制器
 * 提供用户管理、图书管理、分类管理、订单管理功能
 * 
 * 权限说明：
 * - 仅管理员(ROLE_ADMIN)可访问
 * - 普通用户(USER)和游客(VISITOR)无权访问
 * 
 * @author bookstore
 */
@Tag(name = "后台管理", description = "管理员接口（仅ROLE_ADMIN可访问）")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final BookService bookService;
    private final OrderService orderService;

    // ==================== 用户管理 ====================

    /**
     * 获取用户列表
     * 支持关键词搜索
     */
    @Operation(summary = "用户列表", description = "分页获取用户列表，支持关键词搜索")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限（非ADMIN角色）")
    })
    @GetMapping("/users")
    public Result<PageResult<UserInfoResponse>> getUserList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(userService.getUserList(page, size, keyword)));
    }

    /**
     * 修改用户状态（启用/禁用）
     */
    @Operation(summary = "修改用户状态", description = "启用或禁用用户账号")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @Parameter(description = "用户ID", required = true) @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        userService.updateUserStatus(id, body.get("status"));
        return Result.success("修改成功", null);
    }

    // ==================== 图书管理 ====================

    /**
     * 获取图书管理列表
     * 支持按分类、状态筛选和关键词搜索
     */
    @Operation(summary = "图书管理列表", description = "分页获取图书列表，支持多条件筛选")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping("/books")
    public Result<PageResult<BookResponse>> getAdminBookList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：1-上架，0-下架") @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(bookService.getAdminBookList(page, size, categoryId, keyword, status)));
    }

    /**
     * 新增图书
     */
    @Operation(summary = "新增图书", description = "添加新图书")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "分类不存在")
    })
    @PostMapping("/books")
    public Result<Void> createBook(@Valid @RequestBody BookRequest request) {
        bookService.createBook(request);
        return Result.success("添加成功", null);
    }

    /**
     * 修改图书信息
     */
    @Operation(summary = "修改图书", description = "更新图书信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书或分类不存在")
    })
    @PutMapping("/books/{id}")
    public Result<Void> updateBook(
            @Parameter(description = "图书ID", required = true) @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        bookService.updateBook(id, request);
        return Result.success("修改成功", null);
    }

    /**
     * 删除图书
     */
    @Operation(summary = "删除图书", description = "删除指定图书")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书不存在")
    })
    @DeleteMapping("/books/{id}")
    public Result<Void> deleteBook(
            @Parameter(description = "图书ID", required = true) @PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("删除成功", null);
    }

    /**
     * 上下架图书
     */
    @Operation(summary = "上下架图书", description = "修改图书上下架状态")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书不存在")
    })
    @PutMapping("/books/{id}/status")
    public Result<Void> updateBookStatus(
            @Parameter(description = "图书ID", required = true) @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        bookService.updateBookStatus(id, body.get("status"));
        return Result.success("修改成功", null);
    }

    // ==================== 分类管理 ====================

    /**
     * 获取分类列表
     */
    @Operation(summary = "分类管理列表", description = "获取所有图书分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping("/categories")
    public Result<List<BookCategory>> getAdminCategoryList() {
        return Result.success(bookService.getCategoryList());
    }

    /**
     * 新增分类
     */
    @Operation(summary = "新增分类", description = "添加新图书分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功"),
            @ApiResponse(responseCode = "400", description = "分类名称已存在"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @PostMapping("/categories")
    public Result<Void> createCategory(@Valid @RequestBody CategoryRequest request) {
        bookService.createCategory(request.getCategoryName());
        return Result.success("添加成功", null);
    }

    /**
     * 修改分类
     */
    @Operation(summary = "修改分类", description = "更新分类名称")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "分类名称已存在"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "分类不存在")
    })
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(
            @Parameter(description = "分类ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        bookService.updateCategory(id, request.getCategoryName());
        return Result.success("修改成功", null);
    }

    /**
     * 删除分类
     */
    @Operation(summary = "删除分类", description = "删除图书分类（分类下有图书时不可删除）")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "400", description = "分类下有图书，无法删除"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "分类不存在")
    })
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(
            @Parameter(description = "分类ID", required = true) @PathVariable Long id) {
        bookService.deleteCategory(id);
        return Result.success("删除成功", null);
    }

    // ==================== 订单管理 ====================

    /**
     * 获取订单管理列表
     * 支持按支付状态和订单状态筛选
     */
    @Operation(summary = "订单管理列表", description = "分页获取所有订单，支持状态筛选")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping("/orders")
    public Result<PageResult<OrderResponse>> getAdminOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "支付状态：0-未支付，1-已支付") @RequestParam(required = false) Integer payStatus,
            @Parameter(description = "订单状态：待发货/已发货/已完成") @RequestParam(required = false) String orderStatus) {
        return Result.success(PageResult.of(orderService.getAdminOrders(page, size, payStatus, orderStatus)));
    }

    /**
     * 修改订单状态
     */
    @Operation(summary = "修改订单状态", description = "更新订单状态（待发货/已发货/已完成）")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "订单不存在")
    })
    @PutMapping("/orders/{id}/status")
    public Result<Void> updateOrderStatus(
            @Parameter(description = "订单ID", required = true) @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {
        orderService.updateOrderStatus(id, request.getOrderStatus());
        return Result.success("修改成功", null);
    }
}
