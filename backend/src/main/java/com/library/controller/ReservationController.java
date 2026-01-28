package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.service.IReservationService;
import com.library.vo.ReservationVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    @Autowired
    private IReservationService reservationService;
    
    @PostMapping
    public Result<Void> reserveBook(@RequestParam Long bookId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reservationService.reserveBook(userId, bookId);
        return Result.success();
    }
    
    @GetMapping("/my")
    public Result<IPage<ReservationVO>> getMyReservations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(reservationService.getMyReservations(userId, page, size));
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelReservation(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        reservationService.cancelReservation(id, userId);
        return Result.success();
    }
}

