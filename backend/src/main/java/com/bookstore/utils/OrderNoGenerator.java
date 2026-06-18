package com.bookstore.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成工具类
 * 格式：时间戳(14位) + 用户ID后4位 + 序列号(4位)
 */
public final class OrderNoGenerator {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger SEQUENCE = new AtomicInteger(0);
    
    private OrderNoGenerator() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }
    
    /**
     * 生成订单号
     * @param userId 用户ID
     * @return 订单号
     */
    public static String generate(Long userId) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String userSuffix = String.format("%04d", userId % 10000);
        String sequence = String.format("%04d", SEQUENCE.incrementAndGet() % 10000);
        return timestamp + userSuffix + sequence;
    }
}
