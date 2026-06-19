package com.bookstore.service;

import com.bookstore.common.PageResult;
import com.bookstore.dto.response.FavoriteItemResponse;

public interface FavoriteService {
    void addFavorite(Long bookId);
    void cancelFavorite(Long bookId);
    PageResult<FavoriteItemResponse> getFavoriteList(Integer page, Integer size);
    boolean isFavorite(Long bookId);
}
