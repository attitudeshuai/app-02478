package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.request.AddressRequest;
import com.bookstore.entity.UserAddress;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.UserAddressMapper;
import com.bookstore.service.AddressService;
import com.bookstore.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户地址服务实现类
 * 所有操作都包含资源所有权验证，确保用户只能操作自己的地址
 * 
 * @author bookstore
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final UserAddressMapper addressMapper;

    /**
     * 获取当前用户的地址列表
     * 按默认地址优先、创建时间倒序排列
     * 
     * @return 地址列表
     */
    @Override
    public List<UserAddress> getAddressList() {
        Long userId = SecurityUtils.getCurrentUserId();
        return addressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getCreateTime)
        );
    }

    /**
     * 获取当前用户的默认地址
     * 如果没有默认地址，返回第一个地址；如果没有任何地址，返回null
     * 
     * @return 默认地址或null
     */
    @Override
    public UserAddress getDefaultAddress() {
        Long userId = SecurityUtils.getCurrentUserId();
        // 先查默认地址
        UserAddress defaultAddr = addressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
        );
        if (defaultAddr != null) {
            return defaultAddr;
        }
        // 没有默认地址则返回第一个
        return addressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    /**
     * 新增收货地址
     * 如果设为默认地址，会自动取消其他默认地址
     * 
     * @param request 地址请求，包含收件人、电话、地址、是否默认
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAddress(AddressRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setRecipient(request.getRecipient());
        address.setPhone(request.getPhone());
        address.setAddress(request.getAddress());
        address.setIsDefault(request.getIsDefault() ? 1 : 0);
        
        // 如果设为默认，取消其他默认地址
        if (request.getIsDefault()) {
            clearDefaultAddress(userId);
        }
        
        addressMapper.insert(address);
        log.info("新增地址: userId={}", userId);
    }

    /**
     * 更新收货地址
     * 包含资源所有权验证，确保只能更新自己的地址
     * 
     * @param id 地址ID
     * @param request 地址请求
     * @throws BusinessException 地址不存在或不属于当前用户时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long id, AddressRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证：确保地址属于当前用户
        UserAddress address = addressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getId, id)
                        .eq(UserAddress::getUserId, userId)
        );
        if (address == null) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }
        
        address.setRecipient(request.getRecipient());
        address.setPhone(request.getPhone());
        address.setAddress(request.getAddress());
        address.setIsDefault(request.getIsDefault() ? 1 : 0);
        
        if (request.getIsDefault()) {
            clearDefaultAddress(userId);
        }
        
        addressMapper.updateById(address);
        log.info("更新地址: addressId={}", id);
    }

    /**
     * 删除收货地址
     * 包含资源所有权验证，确保只能删除自己的地址
     * 
     * @param id 地址ID
     * @throws BusinessException 地址不存在或不属于当前用户时抛出
     */
    @Override
    public void deleteAddress(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证：通过userId条件确保只能删除自己的地址
        int deleted = addressMapper.delete(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getId, id)
                        .eq(UserAddress::getUserId, userId)
        );
        if (deleted == 0) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }
        log.info("删除地址: addressId={}", id);
    }

    /**
     * 设置默认地址
     * 包含资源所有权验证，会自动取消其他默认地址
     * 
     * @param id 地址ID
     * @throws BusinessException 地址不存在或不属于当前用户时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证
        UserAddress address = addressMapper.selectOne(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getId, id)
                        .eq(UserAddress::getUserId, userId)
        );
        if (address == null) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }
        
        clearDefaultAddress(userId);
        
        address.setIsDefault(1);
        addressMapper.updateById(address);
        log.info("设置默认地址: addressId={}", id);
    }

    /**
     * 清除用户的默认地址标记
     * 
     * @param userId 用户ID
     */
    private void clearDefaultAddress(Long userId) {
        UserAddress update = new UserAddress();
        update.setIsDefault(0);
        addressMapper.update(update,
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
        );
    }
}
