package com.library.dto;

import jakarta.validation.constraints.NotNull;


import java.time.LocalDate;


public class BorrowDTO {
    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotNull(message = "预计归还时间")
    private LocalDate returnDate;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
}

