package com.bookstore.common;

import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "服务器内部错误"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    
    // 业务错误码
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "账号已被禁用"),
    USERNAME_EXISTS(1003, "用户名已存在"),
    PASSWORD_ERROR(1004, "密码错误"),
    
    BOOK_NOT_FOUND(2001, "图书不存在"),
    BOOK_OFF_SHELF(2002, "图书已下架"),
    STOCK_NOT_ENOUGH(2003, "库存不足"),
    
    CATEGORY_NOT_FOUND(3001, "分类不存在"),
    CATEGORY_HAS_BOOKS(3002, "分类下存在图书，无法删除"),
    
    CART_ITEM_NOT_FOUND(4001, "购物车项不存在"),
    CART_EMPTY(4002, "购物车为空"),
    
    ORDER_NOT_FOUND(5001, "订单不存在"),
    ORDER_ALREADY_PAID(5002, "订单已支付"),
    ORDER_STATUS_ERROR(5003, "订单状态错误"),
    
    ADDRESS_NOT_FOUND(6001, "地址不存在"),
    
    FAVORITE_ALREADY_EXISTS(7001, "该图书已在收藏列表中"),
    FAVORITE_NOT_FOUND(7002, "收藏记录不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
