package com.bookstore.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoResponse {
    private Long id;
    private String username;
    private String role;
    private Integer status;
    private LocalDateTime createTime;
}
