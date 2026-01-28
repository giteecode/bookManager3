package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.dto.AuditDTO;
import com.library.dto.BorrowDTO;
import com.library.dto.RenewDTO;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.UserMapper;
import com.library.service.IBorrowService;
import com.library.service.INotificationService;
import com.library.service.IReservationService;
import com.library.vo.BorrowRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class BorrowServiceImpl implements IBorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private IReservationService reservationService;

    @Transactional
    @Override
    public void borrowBook(Long userId, BorrowDTO dto) {
        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        if (book.getStatus() == Constants.BOOK_STATUS_OFFLINE) {
            throw new BusinessException("图书已下架");
        }

        if (book.getAvailableQuantity() <= 0) {
            throw new BusinessException("图书库存不足");
        }

        // 检查用户是否有逾期图书
        Long overdueCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED)
                .gt(BorrowRecord::getOverdueDays, 0));

        if (overdueCount > 0) {
            throw new BusinessException("您有逾期图书未归还，无法借阅");
        }

        // 检查用户当前借阅数量
        Long borrowCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED));

        if (borrowCount >= Constants.MAX_BORROW_COUNT) {
            throw new BusinessException("借阅数量已达上限");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(dto.getBookId());
        record.setBorrowDate(LocalDateTime.now());
        //record.setExpectedReturnDate(LocalDate.now().plusDays(Constants.BORROW_DAYS));
        record.setExpectedReturnDate(dto.getReturnDate());
        record.setStatus(Constants.BORROW_STATUS_PENDING);
        record.setOverdueDays(0);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        borrowRecordMapper.insert(record);
    }

    @Transactional
    @Override
    public void auditBorrow(Long recordId, Long adminId, AuditDTO dto) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }

        if (record.getStatus() != Constants.BORROW_STATUS_PENDING) {
            throw new BusinessException("该记录已审核");
        }

        Book book = bookMapper.selectById(record.getBookId());
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        if (dto.getStatus() == Constants.BORROW_STATUS_BORROWED) {
            if (book.getAvailableQuantity() <= 0) {
                throw new BusinessException("图书库存不足");
            }

            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            book.setBorrowCount(book.getBorrowCount() + 1);
            book.setUpdatedAt(LocalDateTime.now());
            bookMapper.updateById(book);
        }

        record.setStatus(dto.getStatus());
        record.setAuditUserId(adminId);
        record.setAuditRemark(dto.getRemark());
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        // 发送通知
        String notificationTitle = dto.getStatus() == Constants.BORROW_STATUS_BORROWED ? "借阅申请通过" : "借阅申请被拒绝";
        String notificationContent = "您的图书《" + book.getTitle() + "》借阅申请已" +
                (dto.getStatus() == Constants.BORROW_STATUS_BORROWED ? "通过" : "被拒绝");
        if (dto.getRemark() != null && !dto.getRemark().isEmpty()) {
            notificationContent += "，备注：" + dto.getRemark();
        }
        notificationService.createNotification(record.getUserId(), Constants.NOTIFICATION_TYPE_AUDIT,
                notificationTitle, notificationContent);
    }

    @Transactional
    @Override
    public void returnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }

        if (record.getStatus() != Constants.BORROW_STATUS_BORROWED) {
            throw new BusinessException("该图书未借出");
        }

        Book book = bookMapper.selectById(record.getBookId());
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);

        record.setActualReturnDate(LocalDateTime.now());
        record.setStatus(Constants.BORROW_STATUS_RETURNED);
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        // 检查预约队列
        reservationService.processReservationQueue(record.getBookId());
    }

    @Override
    public IPage<BorrowRecordVO> getMyBorrows(Long userId, Integer page, Integer size, Integer status) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getUserId, userId);

        if (status != null) {
            wrapper.eq(BorrowRecord::getStatus, status);
        }

        wrapper.orderByDesc(BorrowRecord::getCreatedAt);
        IPage<BorrowRecord> recordPage = borrowRecordMapper.selectPage(pageParam, wrapper);

        return recordPage.convert(this::convertToVO);
    }

    @Override
    public IPage<BorrowRecordVO> getAllBorrows(Integer page, Integer size, Long userId, Long bookId,
                                                Integer status, String keyword) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(BorrowRecord::getUserId, userId);
        }

        if (bookId != null) {
            wrapper.eq(BorrowRecord::getBookId, bookId);
        }

        if (status != null) {
            wrapper.eq(BorrowRecord::getStatus, status);
        }

        wrapper.orderByDesc(BorrowRecord::getCreatedAt);
        IPage<BorrowRecord> recordPage = borrowRecordMapper.selectPage(pageParam, wrapper);

        return recordPage.convert(this::convertToVO);
    }

    @Override
    public IPage<BorrowRecordVO> getOverdueBorrows(Integer page, Integer size) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED);
        wrapper.gt(BorrowRecord::getOverdueDays, 0);
        wrapper.orderByDesc(BorrowRecord::getOverdueDays);

        IPage<BorrowRecord> recordPage = borrowRecordMapper.selectPage(pageParam, wrapper);
        return recordPage.convert(this::convertToVO);
    }

    @Override
    public BorrowRecordVO getBorrowDetail(Long id) {
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        return convertToVO(record);
    }

    @Override
    public void checkOverdue() {
        LambdaQueryWrapper<BorrowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED);

        java.util.List<BorrowRecord> records = borrowRecordMapper.selectList(wrapper);

        for (BorrowRecord record : records) {
            LocalDate expectedReturnDate = record.getExpectedReturnDate();
            LocalDate today = LocalDate.now();

            if (today.isAfter(expectedReturnDate)) {
                long overdueDays = ChronoUnit.DAYS.between(expectedReturnDate, today);

                if (record.getOverdueDays() == 0) {
                    Book book = bookMapper.selectById(record.getBookId());
                    notificationService.createNotification(record.getUserId(),
                            Constants.NOTIFICATION_TYPE_OVERDUE,
                            "图书逾期提醒",
                            "您借阅的图书《" + book.getTitle() + "》已逾期" + overdueDays + "天，请尽快归还");
                }

                record.setOverdueDays((int) overdueDays);
                record.setUpdatedAt(LocalDateTime.now());
                borrowRecordMapper.updateById(record);
            }
        }
    }

    @Override
    public void renew(RenewDTO dto) {
        BorrowRecord record = borrowRecordMapper.selectById(dto.getRecordId());
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }

        if (record.getStatus() != Constants.BORROW_STATUS_BORROWED) {
            throw new BusinessException("该图书未借出");
        }
        if(record.getReason()!=null && !"".equals(record.getReason())){
            throw new BusinessException("该图书只能续借一次");
        }
        // 3. 核心判断：expectedReturnDate加60天 大于 newReturnDate 则抛异常
        LocalDate expectedReturnDatePlus = record.getExpectedReturnDate().plusDays(60);
        if (dto.getNewReturnDate().isAfter(expectedReturnDatePlus)) {
            throw new BusinessException("只能续借60天");
        }
        record.setExpectedReturnDate(dto.getNewReturnDate());
        record.setUpdatedAt(LocalDateTime.now());
        record.setReason(dto.getReason());
        borrowRecordMapper.updateById(record);
    }

    private BorrowRecordVO convertToVO(BorrowRecord record) {
        BorrowRecordVO vo = new BorrowRecordVO();
        BeanUtil.copyProperties(record, vo);

        User user = userMapper.selectById(record.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
        }

        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            vo.setBookTitle(book.getTitle());
            vo.setBookIsbn(book.getIsbn());
            vo.setBookCover(book.getCoverImage());
        }

        if (record.getAuditUserId() != null) {
            User auditUser = userMapper.selectById(record.getAuditUserId());
            if (auditUser != null) {
                vo.setAuditUsername(auditUser.getUsername());
            }
        }

        return vo;
    }
}

