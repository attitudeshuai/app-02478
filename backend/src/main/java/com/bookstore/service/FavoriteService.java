package com.bookstore.service;

import com.bookstore.common.PageResult;
import com.bookstore.dto.request.FavoriteRequest;
import com.bookstore.dto.response.FavoriteItemResponse;

public interface FavoriteService {
    void addFavorite(FavoriteRequest request);
    void cancelFavorite(Long bookId);
    void cancelFavoriteById(Long id);
    PageResult<FavoriteItemResponse> getFavoriteList(Integer pageNum, Integer pageSize);
    boolean isFavorited(Long bookId);
}
