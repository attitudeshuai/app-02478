package com.bookstore.service;

import com.bookstore.common.PageResult;
import com.bookstore.dto.request.FavoriteRequest;
import com.bookstore.dto.response.FavoriteItemResponse;

public interface UserFavoriteService {
    void addFavorite(FavoriteRequest request);
    void removeFavorite(Long id);
    void removeFavoriteByBookId(Long bookId);
    PageResult<FavoriteItemResponse> getFavoriteList(Integer pageNum, Integer pageSize);
    boolean isFavorite(Long bookId);
}
