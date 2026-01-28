package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.service.IBookService;
import com.library.vo.BookVO;
import com.library.vo.HotBookVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private IBookService bookService;

    @GetMapping
    public Result<IPage<BookVO>> getBookList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(bookService.getBookList(page, size, categoryId, keyword, 1));
    }

    @GetMapping("/{id}")
    public Result<BookVO> getBookById(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    @GetMapping("/search")
    public Result<IPage<BookVO>> searchBooks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(bookService.searchBooks(page, size, keyword));
    }

    @GetMapping("/recommendBooksByCF")
    public Result<IPage<BookVO>> recommendBooksByCF(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(bookService.recommendBooksByCF(userId, 1, 10));
    }
}

