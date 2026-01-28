package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.dto.BookDTO;
import com.library.service.IBookService;
import com.library.vo.BookVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/books")
public class AdminBookController {

    @Autowired
    private IBookService bookService;

    @GetMapping
    public Result<IPage<BookVO>> getBookList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(bookService.getBookList(page, size, categoryId, keyword, status));
    }

    @PostMapping
    public Result<Void> addBook(@Valid @RequestBody BookDTO dto) {
        bookService.addBook(dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateBook(@PathVariable Long id, @Valid @RequestBody BookDTO dto) {
        bookService.updateBook(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateBookStatus(@PathVariable Long id, @RequestParam Integer status) {
        bookService.updateBookStatus(id, status);
        return Result.success();
    }

    @PostMapping("/{id}/cover")
    public Result<String> uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        String coverUrl = bookService.uploadCover(id, file);
        return Result.success("上传成功", coverUrl);
    }

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String url = bookService.upload(file);
        return Result.success("上传成功", url);
    }
}

