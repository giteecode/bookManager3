package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.AuditDTO;
import com.library.dto.BorrowDTO;
import com.library.dto.RenewDTO;
import com.library.vo.BorrowRecordVO;

/**
 * 借阅服务接口
 */
public interface IBorrowService {

    /**
     * 借阅图书
     */
    void borrowBook(Long userId, BorrowDTO dto);

    /**
     * 审核借阅申请
     */
    void auditBorrow(Long recordId, Long adminId, AuditDTO dto);

    /**
     * 归还图书
     */
    void returnBook(Long recordId);

    /**
     * 获取我的借阅记录
     */
    IPage<BorrowRecordVO> getMyBorrows(Long userId, Integer page, Integer size, Integer status);

    /**
     * 获取所有借阅记录（管理员）
     */
    IPage<BorrowRecordVO> getAllBorrows(Integer page, Integer size, Long userId, Long bookId,
                                        Integer status, String keyword);

    /**
     * 获取逾期借阅记录
     */
    IPage<BorrowRecordVO> getOverdueBorrows(Integer page, Integer size);

    /**
     * 获取借阅详情
     */
    BorrowRecordVO getBorrowDetail(Long id);

    /**
     * 检查逾期（定时任务）
     */
    void checkOverdue();

    /**
     * 续借图书
     */
    void renew(RenewDTO dto);
}

