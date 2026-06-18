package com.bookstore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.ResultCode;
import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.entity.BookCategory;
import com.bookstore.entity.BookInfo;
import com.bookstore.entity.OrderItem;
import com.bookstore.entity.ShoppingCart;
import com.bookstore.exception.BusinessException;
import com.bookstore.mapper.BookCategoryMapper;
import com.bookstore.mapper.BookInfoMapper;
import com.bookstore.mapper.OrderItemMapper;
import com.bookstore.mapper.ShoppingCartMapper;
import com.bookstore.service.BookService;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 图书服务实现类
 * 使用MPJLambdaWrapper实现图书与分类的Join查询
 * 
 * @author bookstore
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookInfoMapper bookMapper;
    private final BookCategoryMapper categoryMapper;
    private final ShoppingCartMapper cartMapper;
    private final OrderItemMapper orderItemMapper;

    /**
     * 获取图书列表（用户端）
     * 使用MPJLambdaWrapper一次性Join查询图书和分类信息
     * 
     * @param page 页码
     * @param size 每页数量
     * @param categoryId 分类ID（可选）
     * @param keyword 搜索关键词（可选，匹配书名或作者）
     * @return 分页图书响应
     */
    @Override
    public IPage<BookResponse> getBookList(Integer page, Integer size, Long categoryId, String keyword) {
        Page<BookResponse> pageParam = new Page<>(page, size);
        
        // 使用MPJLambdaWrapper进行Join查询，一次性获取图书和分类名称
        MPJLambdaWrapper<BookInfo> wrapper = new MPJLambdaWrapper<BookInfo>()
                .selectAll(BookInfo.class)
                .selectAs(BookCategory::getCategoryName, BookResponse::getCategoryName)
                .leftJoin(BookCategory.class, BookCategory::getId, BookInfo::getCategoryId)
                .eq(BookInfo::getStatus, 1) // 只查询上架图书
                .eq(categoryId != null, BookInfo::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(BookInfo::getBookName, keyword)
                        .or()
                        .like(BookInfo::getAuthor, keyword))
                .orderByDesc(BookInfo::getCreateTime);
        
        return bookMapper.selectJoinPage(pageParam, BookResponse.class, wrapper);
    }

    /**
     * 获取图书详情
     * 使用MPJLambdaWrapper一次性获取图书和分类信息
     * 
     * @param id 图书ID
     * @return 图书详情响应
     * @throws BusinessException 图书不存在时抛出
     */
    @Override
    public BookResponse getBookDetail(Long id) {
        MPJLambdaWrapper<BookInfo> wrapper = new MPJLambdaWrapper<BookInfo>()
                .selectAll(BookInfo.class)
                .selectAs(BookCategory::getCategoryName, BookResponse::getCategoryName)
                .leftJoin(BookCategory.class, BookCategory::getId, BookInfo::getCategoryId)
                .eq(BookInfo::getId, id);
        
        BookResponse response = bookMapper.selectJoinOne(BookResponse.class, wrapper);
        if (response == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        return response;
    }

    /**
     * 获取所有图书分类列表
     * 
     * @return 分类列表
     */
    @Override
    public List<BookCategory> getCategoryList() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<BookCategory>().orderByAsc(BookCategory::getId)
        );
    }

    /**
     * 获取图书列表（管理端）
     * 支持按状态筛选，使用MPJLambdaWrapper进行Join查询
     * 
     * @param page 页码
     * @param size 每页数量
     * @param categoryId 分类ID（可选）
     * @param keyword 搜索关键词（可选）
     * @param status 图书状态（可选，1-上架，0-下架）
     * @return 分页图书响应
     */
    @Override
    public IPage<BookResponse> getAdminBookList(Integer page, Integer size, Long categoryId, String keyword, Integer status) {
        Page<BookResponse> pageParam = new Page<>(page, size);
        
        MPJLambdaWrapper<BookInfo> wrapper = new MPJLambdaWrapper<BookInfo>()
                .selectAll(BookInfo.class)
                .selectAs(BookCategory::getCategoryName, BookResponse::getCategoryName)
                .leftJoin(BookCategory.class, BookCategory::getId, BookInfo::getCategoryId)
                .eq(status != null, BookInfo::getStatus, status)
                .eq(categoryId != null, BookInfo::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(BookInfo::getBookName, keyword)
                        .or()
                        .like(BookInfo::getAuthor, keyword))
                .orderByDesc(BookInfo::getCreateTime);
        
        return bookMapper.selectJoinPage(pageParam, BookResponse.class, wrapper);
    }

    /**
     * 新增图书
     * 
     * @param request 图书请求
     * @throws BusinessException 分类不存在时抛出
     */
    @Override
    public void createBook(BookRequest request) {
        // 验证分类存在
        BookCategory category = categoryMapper.selectById(request.getCategoryId());
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        BookInfo book = new BookInfo();
        BeanUtils.copyProperties(request, book);
        book.setStatus(1);
        bookMapper.insert(book);
        log.info("新增图书: {}", request.getBookName());
    }

    /**
     * 更新图书信息
     * 
     * @param id 图书ID
     * @param request 图书请求
     * @throws BusinessException 图书或分类不存在时抛出
     */
    @Override
    public void updateBook(Long id, BookRequest request) {
        BookInfo book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        
        if (request.getCategoryId() != null) {
            BookCategory category = categoryMapper.selectById(request.getCategoryId());
            if (category == null) {
                throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
            }
        }
        
        BeanUtils.copyProperties(request, book);
        bookMapper.updateById(book);
        log.info("更新图书: id={}", id);
    }

    /**
     * 删除图书
     * 检查是否有关联的购物车项或订单项
     * 
     * @param id 图书ID
     * @throws BusinessException 图书不存在或有关联数据时抛出
     */
    @Override
    public void deleteBook(Long id) {
        BookInfo book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        
        // 检查是否有关联的购物车项
        Long cartCount = cartMapper.selectCount(
                new LambdaQueryWrapper<ShoppingCart>().eq(ShoppingCart::getBookId, id)
        );
        if (cartCount > 0) {
            throw new BusinessException(400, "该图书已被添加到购物车，无法删除");
        }
        
        // 检查是否有关联的订单项
        Long orderItemCount = orderItemMapper.selectCount(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getBookId, id)
        );
        if (orderItemCount > 0) {
            throw new BusinessException(400, "该图书已有订单记录，无法删除");
        }
        
        bookMapper.deleteById(id);
        log.info("删除图书: id={}", id);
    }

    /**
     * 更新图书上下架状态
     * 
     * @param id 图书ID
     * @param status 状态（1-上架，0-下架）
     * @throws BusinessException 图书不存在时抛出
     */
    @Override
    public void updateBookStatus(Long id, Integer status) {
        BookInfo book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        book.setStatus(status);
        bookMapper.updateById(book);
        log.info("更新图书状态: id={}, status={}", id, status);
    }

    /**
     * 新增图书分类
     * 
     * @param categoryName 分类名称
     * @throws BusinessException 分类名称已存在时抛出
     */
    @Override
    public void createCategory(String categoryName) {
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<BookCategory>().eq(BookCategory::getCategoryName, categoryName)
        );
        if (count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }
        
        BookCategory category = new BookCategory();
        category.setCategoryName(categoryName);
        categoryMapper.insert(category);
        log.info("新增分类: {}", categoryName);
    }

    /**
     * 更新图书分类
     * 
     * @param id 分类ID
     * @param categoryName 新分类名称
     * @throws BusinessException 分类不存在或名称重复时抛出
     */
    @Override
    public void updateCategory(Long id, String categoryName) {
        BookCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<BookCategory>()
                        .eq(BookCategory::getCategoryName, categoryName)
                        .ne(BookCategory::getId, id)
        );
        if (count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }
        
        category.setCategoryName(categoryName);
        categoryMapper.updateById(category);
        log.info("更新分类: id={}", id);
    }

    /**
     * 删除图书分类
     * 
     * @param id 分类ID
     * @throws BusinessException 分类不存在或分类下有图书时抛出
     */
    @Override
    public void deleteCategory(Long id) {
        BookCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        Long bookCount = bookMapper.selectCount(
                new LambdaQueryWrapper<BookInfo>().eq(BookInfo::getCategoryId, id)
        );
        if (bookCount > 0) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_BOOKS);
        }
        
        categoryMapper.deleteById(id);
        log.info("删除分类: id={}", id);
    }
}
