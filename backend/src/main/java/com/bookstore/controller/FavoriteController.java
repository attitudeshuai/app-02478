package com.bookstore.controller;

import com.bookstore.common.PageResult;
import com.bookstore.common.Result;
import com.bookstore.dto.response.FavoriteItemResponse;
import com.bookstore.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收藏管理", description = "用户收藏图书接口（仅ROLE_USER可访问）")
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "收藏图书", description = "将指定图书添加到当前用户的收藏列表")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "收藏成功"),
            @ApiResponse(responseCode = "400", description = "该图书已收藏"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "图书不存在")
    })
    @PostMapping("/{bookId}")
    public Result<Void> addFavorite(
            @Parameter(description = "图书ID", required = true) @PathVariable Long bookId) {
        favoriteService.addFavorite(bookId);
        return Result.success("收藏成功", null);
    }

    @Operation(summary = "取消收藏", description = "将指定图书从当前用户的收藏列表中移除")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "取消收藏成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "收藏记录不存在")
    })
    @DeleteMapping("/{bookId}")
    public Result<Void> cancelFavorite(
            @Parameter(description = "图书ID", required = true) @PathVariable Long bookId) {
        favoriteService.cancelFavorite(bookId);
        return Result.success("取消收藏成功", null);
    }

    @Operation(summary = "收藏列表", description = "分页获取当前用户的收藏列表，包含图书基本信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping
    public Result<PageResult<FavoriteItemResponse>> getFavoriteList(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(favoriteService.getFavoriteList(page, size));
    }

    @Operation(summary = "检查是否已收藏", description = "检查指定图书是否已被当前用户收藏")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping("/check/{bookId}")
    public Result<Boolean> isFavorite(
            @Parameter(description = "图书ID", required = true) @PathVariable Long bookId) {
        return Result.success(favoriteService.isFavorite(bookId));
    }
}
