package com.bookstore.service;

import com.bookstore.dto.request.CartRequest;
import com.bookstore.dto.request.CartUpdateRequest;
import com.bookstore.dto.response.CartResponse;

public interface CartService {
    CartResponse getCartList();
    void addToCart(CartRequest request);
    void updateCartItem(Long id, CartUpdateRequest request);
    void deleteCartItem(Long id);
    void clearCart();
}
