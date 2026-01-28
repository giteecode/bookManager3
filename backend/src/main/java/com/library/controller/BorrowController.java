package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.dto.AuditDTO;
import com.library.dto.BorrowDTO;
import com.library.dto.RenewDTO;
import com.library.service.IBorrowService;
import com.library.vo.BorrowRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @Autowired
    private IBorrowService borrowService;

    @PostMapping
    public Result<Void> borrowBook(@Valid @RequestBody BorrowDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        borrowService.borrowBook(userId, dto);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<IPage<BorrowRecordVO>> getMyBorrows(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(borrowService.getMyBorrows(userId, page, size, status));
    }

    @PostMapping("/{id}/return")
    public Result<Void> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return Result.success();
    }

    @PostMapping("/renew")
    public Result<Void> renew(@Valid @RequestBody RenewDTO dto) {
        borrowService.renew(dto);
        return Result.success();
    }
}

