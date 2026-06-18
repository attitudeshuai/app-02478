package com.bookstore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.dto.response.UserInfoResponse;

public interface UserService {
    IPage<UserInfoResponse> getUserList(Integer page, Integer size, String keyword);
    void updateUserStatus(Long id, Integer status);
}
