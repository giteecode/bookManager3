package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.service.IReservationService;
import com.library.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {
    
    @Autowired
    private IReservationService reservationService;
    
    @GetMapping
    public Result<IPage<ReservationVO>> getAllReservations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Integer status) {
        return Result.success(reservationService.getAllReservations(page, size, bookId, status));
    }
    
    @GetMapping("/{id}")
    public Result<ReservationVO> getReservationDetail(@PathVariable Long id) {
        return Result.success(reservationService.getReservationDetail(id));
    }
}

