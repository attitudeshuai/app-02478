package com.bookstore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.dto.response.FavoriteResponse;

public interface FavoriteService {
    void addFavorite(Long bookId);
    void cancelFavorite(Long bookId);
    IPage<FavoriteResponse> getMyFavorites(Integer page, Integer size);
    boolean isFavorited(Long bookId);
}
