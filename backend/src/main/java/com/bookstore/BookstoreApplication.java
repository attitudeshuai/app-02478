package com.bookstore;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 计算机类图书网站后端启动类
 * 
 * @author 肖志民 (202315270216, 软工232)
 */
@SpringBootApplication
@MapperScan("com.bookstore.mapper")
public class BookstoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
