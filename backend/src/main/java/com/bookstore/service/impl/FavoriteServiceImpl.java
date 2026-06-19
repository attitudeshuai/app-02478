package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.PageResult;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.request.FavoriteRequest;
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
    public void addFavorite(FavoriteRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        BookInfo book = bookMapper.selectById(request.getBookId());
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        
        UserFavorite existFavorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getBookId, request.getBookId())
        );
        if (existFavorite != null) {
            throw new BusinessException(ResultCode.FAVORITE_ALREADY_EXISTS);
        }
        
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setBookId(request.getBookId());
        favoriteMapper.insert(favorite);
        log.info("添加收藏: userId={}, bookId={}", userId, request.getBookId());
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
    public void cancelFavoriteById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        int deleted = favoriteMapper.delete(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getId, id)
                        .eq(UserFavorite::getUserId, userId)
        );
        if (deleted == 0) {
            throw new BusinessException(ResultCode.FAVORITE_NOT_FOUND);
        }
        log.info("取消收藏: userId={}, favoriteId={}", userId, id);
    }

    @Override
    public PageResult<FavoriteItemResponse> getFavoriteList(Integer pageNum, Integer pageSize) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Page<FavoriteItemResponse> page = new Page<>(pageNum, pageSize);
        
        MPJLambdaWrapper<UserFavorite> wrapper = new MPJLambdaWrapper<UserFavorite>()
                .selectAll(UserFavorite.class)
                .select(BookInfo::getBookName, BookInfo::getAuthor, BookInfo::getPrice,
                        BookInfo::getCoverUrl, BookInfo::getStock, BookInfo::getStatus)
                .selectAs(UserFavorite::getCreateTime, FavoriteItemResponse::getFavoriteTime)
                .leftJoin(BookInfo.class, BookInfo::getId, UserFavorite::getBookId)
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreateTime);
        
        IPage<FavoriteItemResponse> resultPage = favoriteMapper.selectJoinPage(page, FavoriteItemResponse.class, wrapper);
        
        return PageResult.of(resultPage);
    }

    @Override
    public boolean isFavorited(Long bookId) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return false;
        }
        
        return favoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getBookId, bookId)
        ) > 0;
    }
}
