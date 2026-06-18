package com.bookstore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.entity.BookCategory;

import java.util.List;

public interface BookService {
    IPage<BookResponse> getBookList(Integer page, Integer size, Long categoryId, String keyword);
    BookResponse getBookDetail(Long id);
    List<BookCategory> getCategoryList();
    
    // 管理端
    IPage<BookResponse> getAdminBookList(Integer page, Integer size, Long categoryId, String keyword, Integer status);
    void createBook(BookRequest request);
    void updateBook(Long id, BookRequest request);
    void deleteBook(Long id);
    void updateBookStatus(Long id, Integer status);
    
    // 分类管理
    void createCategory(String categoryName);
    void updateCategory(Long id, String categoryName);
    void deleteCategory(Long id);
}
