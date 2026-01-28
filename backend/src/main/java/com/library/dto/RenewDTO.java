package com.library.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class RenewDTO {
    @NotNull(message = "借阅记录ID不能为空")
    private Long recordId;

    @NotNull(message = "续借截止日期不能为空")
    @Future(message = "续借截止日期必须是未来日期")
    private LocalDate newReturnDate;

    @NotBlank(message = "续借理由不能为空")
    private String reason;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public LocalDate getNewReturnDate() {
        return newReturnDate;
    }

    public void setNewReturnDate(LocalDate newReturnDate) {
        this.newReturnDate = newReturnDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
