package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.PageResult;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.response.FavoriteItemResponse;
import com.bookstore.entity.BookInfo;
import com.bookstore.entity.UserFavorite;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.BookInfoMapper;
import com.bookstore.mapper.UserFavoriteMapper;
import com.bookstore.service.FavoriteService;
import com.bookstore.utils.SecurityUtils;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserFavoriteMapper favoriteMapper;
    private final BookInfoMapper bookMapper;

    @Override
    public void addFavorite(Long bookId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        BookInfo book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        
        UserFavorite existFavorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getBookId, bookId)
        );
        if (existFavorite != null) {
            throw new BusinessException(ResultCode.FAVORITE_ALREADY_EXISTS);
        }
        
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setBookId(bookId);
        favoriteMapper.insert(favorite);
        log.info("添加收藏: userId={}, bookId={}", userId, bookId);
    }

    @Override
    public void cancelFavorite(Long bookId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        int deleted = favoriteMapper.delete(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getBookId, bookId)
        );
        if (deleted == 0) {
            throw new BusinessException(ResultCode.FAVORITE_NOT_FOUND);
        }
        log.info("取消收藏: userId={}, bookId={}", userId, bookId);
    }

    @Override
    public PageResult<FavoriteItemResponse> getFavoriteList(Integer page, Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<FavoriteItemResponse> pageParam = new Page<>(page, size);
        MPJLambdaWrapper<UserFavorite> wrapper = new MPJLambdaWrapper<UserFavorite>()
                .selectAll(UserFavorite.class)
                .select(BookInfo::getBookName, BookInfo::getAuthor, BookInfo::getPrice,
                        BookInfo::getCoverUrl, BookInfo::getStock, BookInfo::getStatus, BookInfo::getCategoryId)
                .leftJoin(BookInfo.class, BookInfo::getId, UserFavorite::getBookId)
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreateTime);
        
        IPage<FavoriteItemResponse> result = favoriteMapper.selectJoinPage(pageParam, FavoriteItemResponse.class, wrapper);
        return PageResult.of(result);
    }

    @Override
    public boolean isFavorite(Long bookId) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return false;
        }
        UserFavorite favorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getBookId, bookId)
        );
        return favorite != null;
    }
}
