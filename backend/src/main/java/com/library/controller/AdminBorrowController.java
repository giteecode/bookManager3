package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.dto.AuditDTO;
import com.library.service.IBorrowService;
import com.library.vo.BorrowRecordVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/borrows")
public class AdminBorrowController {
    
    @Autowired
    private IBorrowService borrowService;
    
    @GetMapping
    public Result<IPage<BorrowRecordVO>> getAllBorrows(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(borrowService.getAllBorrows(page, size, userId, bookId, status, keyword));
    }
    
    @PostMapping("/{id}/audit")
    public Result<Void> auditBorrow(@PathVariable Long id, @Valid @RequestBody AuditDTO dto, 
                                     HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");
        borrowService.auditBorrow(id, adminId, dto);
        return Result.success();
    }
    
    @GetMapping("/overdue")
    public Result<IPage<BorrowRecordVO>> getOverdueBorrows(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(borrowService.getOverdueBorrows(page, size));
    }
    
    @GetMapping("/{id}")
    public Result<BorrowRecordVO> getBorrowDetail(@PathVariable Long id) {
        return Result.success(borrowService.getBorrowDetail(id));
    }
}

