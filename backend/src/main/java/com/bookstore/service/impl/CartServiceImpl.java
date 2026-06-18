package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.request.CartRequest;
import com.bookstore.dto.request.CartUpdateRequest;
import com.bookstore.dto.response.CartItemResponse;
import com.bookstore.dto.response.CartResponse;
import com.bookstore.entity.BookInfo;
import com.bookstore.entity.ShoppingCart;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.BookInfoMapper;
import com.bookstore.mapper.ShoppingCartMapper;
import com.bookstore.service.CartService;
import com.bookstore.utils.SecurityUtils;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 购物车服务实现类
 * 使用MPJLambdaWrapper实现购物车与图书的Join查询，减少数据库访问次数
 * 
 * @author bookstore
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final ShoppingCartMapper cartMapper;
    private final BookInfoMapper bookMapper;

    /**
     * 获取当前用户购物车列表
     * 使用MPJLambdaWrapper一次性Join查询购物车和图书信息
     * 
     * @return 购物车响应对象，包含商品列表、总金额、总数量
     */
    @Override
    public CartResponse getCartList() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 使用MPJLambdaWrapper进行Join查询，一次性获取购物车和图书信息
        MPJLambdaWrapper<ShoppingCart> wrapper = new MPJLambdaWrapper<ShoppingCart>()
                .selectAll(ShoppingCart.class)
                .select(BookInfo::getBookName, BookInfo::getAuthor, BookInfo::getPrice, 
                        BookInfo::getCoverUrl, BookInfo::getStock, BookInfo::getStatus)
                .leftJoin(BookInfo.class, BookInfo::getId, ShoppingCart::getBookId)
                .eq(ShoppingCart::getUserId, userId)
                .orderByDesc(ShoppingCart::getCreateTime);
        
        List<CartItemResponse> items = cartMapper.selectJoinList(CartItemResponse.class, wrapper);
        
        CartResponse response = new CartResponse();
        if (items == null || items.isEmpty()) {
            response.setItems(new ArrayList<>());
            response.setTotalAmount(BigDecimal.ZERO);
            response.setTotalQuantity(0);
            return response;
        }
        
        // 计算总金额和总数量，过滤下架商品
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalQuantity = 0;
        List<CartItemResponse> validItems = new ArrayList<>();
        
        for (CartItemResponse item : items) {
            if (item.getPrice() != null && item.getQuantity() != null) {
                item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                totalAmount = totalAmount.add(item.getSubtotal());
                totalQuantity += item.getQuantity();
                validItems.add(item);
            }
        }
        
        response.setItems(validItems);
        response.setTotalAmount(totalAmount);
        response.setTotalQuantity(totalQuantity);
        return response;
    }

    /**
     * 添加商品到购物车
     * 验证图书存在且上架，检查库存，已存在则增加数量，否则新增
     * 
     * @param request 购物车请求，包含图书ID和数量
     * @throws BusinessException 图书不存在、已下架或库存不足时抛出
     */
    @Override
    public void addToCart(CartRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 验证图书存在且上架
        BookInfo book = bookMapper.selectById(request.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        if (book.getStatus() != 1) {
            throw new BusinessException(ResultCode.BOOK_OFF_SHELF);
        }
        
        // 检查是否已在购物车
        ShoppingCart existCart = cartMapper.selectOne(
                new LambdaQueryWrapper<ShoppingCart>()
                        .eq(ShoppingCart::getUserId, userId)
                        .eq(ShoppingCart::getBookId, request.getBookId())
        );
        
        // 计算总数量并验证库存
        int totalQuantity = request.getQuantity();
        if (existCart != null) {
            totalQuantity += existCart.getQuantity();
        }
        if (totalQuantity > book.getStock()) {
            throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH.getCode(),
                    "库存不足，当前库存：" + book.getStock());
        }
        
        if (existCart != null) {
            // 已存在则增加数量
            existCart.setQuantity(totalQuantity);
            cartMapper.updateById(existCart);
        } else {
            // 不存在则新增
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setBookId(request.getBookId());
            cart.setQuantity(request.getQuantity());
            cartMapper.insert(cart);
        }
        log.info("添加购物车: userId={}, bookId={}", userId, request.getBookId());
    }

    /**
     * 更新购物车商品数量
     * 验证购物车项属于当前用户（资源所有权验证），检查库存
     * 
     * @param id 购物车项ID
     * @param request 更新请求，包含新数量
     * @throws BusinessException 购物车项不存在、不属于当前用户或库存不足时抛出
     */
    @Override
    public void updateCartItem(Long id, CartUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证：确保购物车项属于当前用户
        ShoppingCart cart = cartMapper.selectOne(
                new LambdaQueryWrapper<ShoppingCart>()
                        .eq(ShoppingCart::getId, id)
                        .eq(ShoppingCart::getUserId, userId)
        );
        if (cart == null) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        
        // 验证库存
        BookInfo book = bookMapper.selectById(cart.getBookId());
        if (book != null && request.getQuantity() > book.getStock()) {
            throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH.getCode(),
                    "库存不足，当前库存：" + book.getStock());
        }
        
        cart.setQuantity(request.getQuantity());
        cartMapper.updateById(cart);
        log.info("更新购物车数量: cartId={}, quantity={}", id, request.getQuantity());
    }

    /**
     * 删除购物车商品
     * 验证购物车项属于当前用户（资源所有权验证）
     * 
     * @param id 购物车项ID
     * @throws BusinessException 购物车项不存在或不属于当前用户时抛出
     */
    @Override
    public void deleteCartItem(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 资源所有权验证：确保只能删除自己的购物车项
        int deleted = cartMapper.delete(
                new LambdaQueryWrapper<ShoppingCart>()
                        .eq(ShoppingCart::getId, id)
                        .eq(ShoppingCart::getUserId, userId)
        );
        if (deleted == 0) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        log.info("删除购物车项: cartId={}", id);
    }

    /**
     * 清空当前用户购物车
     */
    @Override
    public void clearCart() {
        Long userId = SecurityUtils.getCurrentUserId();
        cartMapper.delete(
                new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getUserId, userId)
        );
        log.info("清空购物车: userId={}", userId);
    }
}
