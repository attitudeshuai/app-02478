package com.bookstore.service;

import com.bookstore.dto.request.AddressRequest;
import com.bookstore.entity.UserAddress;

import java.util.List;

public interface AddressService {
    List<UserAddress> getAddressList();
    UserAddress getDefaultAddress();
    void createAddress(AddressRequest request);
    void updateAddress(Long id, AddressRequest request);
    void deleteAddress(Long id);
    void setDefaultAddress(Long id);
}
