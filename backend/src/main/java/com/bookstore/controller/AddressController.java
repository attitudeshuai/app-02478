package com.bookstore.controller;

import com.bookstore.common.Result;
import com.bookstore.dto.request.AddressRequest;
import com.bookstore.entity.UserAddress;
import com.bookstore.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址管理控制器
 * 提供用户收货地址的增删改查功能
 * 
 * 权限说明：
 * - 仅普通用户(ROLE_USER)可访问
 * - 游客(VISITOR)和管理员(ADMIN)无权访问
 * 
 * 安全说明：
 * - 所有操作都包含资源所有权验证，用户只能操作自己的地址
 * 
 * @author bookstore
 */
@Tag(name = "地址管理", description = "用户收货地址接口（仅ROLE_USER可访问）")
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /**
     * 获取地址列表
     * 返回当前用户的所有收货地址，默认地址排在前面
     */
    @Operation(summary = "地址列表", description = "获取当前用户的收货地址列表")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限（非USER角色）")
    })
    @GetMapping
    public Result<List<UserAddress>> getAddressList() {
        return Result.success(addressService.getAddressList());
    }

    /**
     * 获取默认地址
     * 返回当前用户的默认收货地址
     */
    @Operation(summary = "获取默认地址", description = "获取当前用户的默认收货地址")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @GetMapping("/default")
    public Result<UserAddress> getDefaultAddress() {
        return Result.success(addressService.getDefaultAddress());
    }

    /**
     * 新增收货地址
     */
    @Operation(summary = "新增地址", description = "添加新的收货地址")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "添加成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限")
    })
    @PostMapping
    public Result<Void> createAddress(@Valid @RequestBody AddressRequest request) {
        addressService.createAddress(request);
        return Result.success("添加成功", null);
    }

    /**
     * 修改收货地址
     * 包含资源所有权验证
     */
    @Operation(summary = "修改地址", description = "更新收货地址信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "地址不存在")
    })
    @PutMapping("/{id}")
    public Result<Void> updateAddress(
            @Parameter(description = "地址ID", required = true) @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {
        addressService.updateAddress(id, request);
        return Result.success("修改成功", null);
    }

    /**
     * 删除收货地址
     * 包含资源所有权验证
     */
    @Operation(summary = "删除地址", description = "删除指定收货地址")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "地址不存在")
    })
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(
            @Parameter(description = "地址ID", required = true) @PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success("删除成功", null);
    }

    /**
     * 设为默认地址
     * 包含资源所有权验证，会自动取消其他默认地址
     */
    @Operation(summary = "设为默认地址", description = "将指定地址设为默认收货地址")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "设置成功"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "地址不存在")
    })
    @PutMapping("/{id}/default")
    public Result<Void> setDefaultAddress(
            @Parameter(description = "地址ID", required = true) @PathVariable Long id) {
        addressService.setDefaultAddress(id);
        return Result.success("设置成功", null);
    }
}
