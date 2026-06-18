package com.bookstore.controller;

import com.bookstore.common.PageResult;
import com.bookstore.common.Result;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.entity.BookCategory;
import com.bookstore.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书浏览控制器
 * 提供图书列表、详情、分类查询接口
 * 
 * 权限说明：
 * - 游客(VISITOR)、普通用户(USER)、管理员(ADMIN)都可访问
 * 
 * @author bookstore
 */
@Tag(name = "图书浏览", description = "图书列表、详情、分类查询接口（游客/用户/管理员可访问）")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * 获取图书列表（分页）
     * 支持按分类筛选和关键词搜索
     */
    @Operation(summary = "图书列表（分页）", description = "获取上架图书列表，支持分类筛选和关键词搜索")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/books")
    public Result<PageResult<BookResponse>> getBookList(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分类ID，可选") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词，匹配书名或作者") @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(bookService.getBookList(page, size, categoryId, keyword)));
    }

    /**
     * 获取图书详情
     */
    @Operation(summary = "图书详情", description = "根据图书ID获取详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "404", description = "图书不存在")
    })
    @GetMapping("/books/{id}")
    public Result<BookResponse> getBookDetail(
            @Parameter(description = "图书ID", required = true) @PathVariable Long id) {
        return Result.success(bookService.getBookDetail(id));
    }

    /**
     * 获取分类列表
     */
    @Operation(summary = "分类列表", description = "获取所有图书分类")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/categories")
    public Result<List<BookCategory>> getCategoryList() {
        return Result.success(bookService.getCategoryList());
    }
}
