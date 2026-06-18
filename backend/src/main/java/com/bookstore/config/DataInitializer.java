package com.bookstore.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookstore.common.RoleConstants;
import com.bookstore.entity.SysUser;
import com.bookstore.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保测试账号密码正确
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initTestUsers();
    }

    private void initTestUsers() {
        // 初始化管理员
        createUserIfNotExists("admin", "admin123", RoleConstants.ROLE_ADMIN);
        // 初始化普通用户
        createUserIfNotExists("user", "user123", RoleConstants.ROLE_USER);
        // 初始化游客
        createUserIfNotExists("visitor", "visitor123", RoleConstants.ROLE_VISITOR);
    }

    private void createUserIfNotExists(String username, String password, String role) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        
        if (count == 0) {
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("初始化测试账号: {} ({})", username, role);
        } else {
            // 更新密码确保正确
            SysUser user = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
            );
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            userMapper.updateById(user);
            log.debug("更新测试账号密码: {}", username);
        }
    }
}
