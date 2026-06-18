package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.response.UserInfoResponse;
import com.bookstore.entity.SysUser;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.SysUserMapper;
import com.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;

    @Override
    public IPage<UserInfoResponse> getUserList(Integer page, Integer size, String keyword) {
        Page<SysUser> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(keyword), SysUser::getUsername, keyword)
                .orderByDesc(SysUser::getCreateTime);
        
        IPage<SysUser> userPage = userMapper.selectPage(pageParam, wrapper);
        
        return userPage.convert(user -> {
            UserInfoResponse response = new UserInfoResponse();
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());
            response.setCreateTime(user.getCreateTime());
            return response;
        });
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 不能禁用管理员账号
        if (status == 0 && "ROLE_ADMIN".equals(user.getRole())) {
            throw new BusinessException(400, "不能禁用管理员账号");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态: userId={}, status={}", id, status);
    }
}
