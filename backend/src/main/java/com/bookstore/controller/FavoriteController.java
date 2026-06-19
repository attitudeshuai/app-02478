package com.bookstore.controller;

import com.bookstore.common.PageResult;
import com.bookstore.common.Result;
import com.bookstore.dto.request.FavoriteRequest;
import com.bookstore.dto.response.FavoriteItemResponse;
import com.bookstore.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "我的收藏", description = "用户收藏管理接口（仅ROLE_USER可访问）")
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏列表", description = "分页获取当前用户的收藏列表，包含图书基本信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限（非USER角色）")
    })
    @GetMapping
    public Result<PageResult<FavoriteItemResponse>> getFavoriteList(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(favoriteService.getFavoriteList(pageNum, pageSize));
    }

    @Operation(summary = "添加收藏", description = "收藏指定图书，重复收藏会提示")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "收藏成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书不存在"),
            @ApiResponse(responseCode = "7001", description = "该图书已收藏")
    })
    @PostMapping
    public Result<Void> addFavorite(@Valid @RequestBody FavoriteRequest request) {
        favoriteService.addFavorite(request);
        return Result.success("收藏成功", null);
    }

    @Operation(summary = "取消收藏(按图书ID)", description = "根据图书ID取消收藏")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "7002", description = "收藏记录不存在")
    })
    @DeleteMapping("/book/{bookId}")
    public Result<Void> cancelFavoriteByBookId(
            @Parameter(description = "图书ID", required = true) @PathVariable Long bookId) {
        favoriteService.cancelFavorite(bookId);
        return Result.success("取消收藏成功", null);
    }

    @Operation(summary = "取消收藏(按收藏ID)", description = "根据收藏记录ID取消收藏")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "7002", description = "收藏记录不存在")
    })
    @DeleteMapping("/{id}")
    public Result<Void> cancelFavoriteById(
            @Parameter(description = "收藏记录ID", required = true) @PathVariable Long id) {
        favoriteService.cancelFavoriteById(id);
        return Result.success("取消收藏成功", null);
    }

    @Operation(summary = "检查是否已收藏", description = "检查指定图书是否已被当前用户收藏")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/check/{bookId}")
    public Result<Boolean> isFavorited(
            @Parameter(description = "图书ID", required = true) @PathVariable Long bookId) {
        return Result.success(favoriteService.isFavorited(bookId));
    }
}
