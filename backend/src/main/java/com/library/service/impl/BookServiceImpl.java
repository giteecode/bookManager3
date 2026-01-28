package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.dto.BookDTO;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Category;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.CategoryMapper;
import com.library.service.IBookService;
import com.library.vo.BookVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements IBookService {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    // 相似用户数量（可配置到常量类）
    private static final int SIMILAR_USER_COUNT = 10;
    // 最小借阅次数（过滤偶然借阅行为）
    private static final int MIN_BORROW_COUNT = 1;



    @Override
    public IPage<BookVO> getBookList(Integer page, Integer size, Long categoryId, String keyword, Integer status) {
        Page<Book> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(Book::getCategoryId, categoryId);
        }

        if (status != null) {
            wrapper.eq(Book::getStatus, status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Book::getTitle, keyword)
                    .or().like(Book::getAuthor, keyword)
                    .or().like(Book::getIsbn, keyword)
                    .or().like(Book::getPublisher, keyword));
        }

        wrapper.orderByDesc(Book::getCreatedAt);
        IPage<Book> bookPage = bookMapper.selectPage(pageParam, wrapper);

        return bookPage.convert(this::convertToVO);
    }

    @Override
    public BookVO getBookById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return convertToVO(book);
    }

    @Override
    public void addBook(BookDTO dto) {
        Book existBook = bookMapper.selectOne(new LambdaQueryWrapper<Book>()
                .eq(Book::getIsbn, dto.getIsbn()));
        if (existBook != null) {
            throw new BusinessException("ISBN已存在");
        }

        Category category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        Book book = new Book();
        BeanUtil.copyProperties(dto, book);
        book.setAvailableQuantity(dto.getTotalQuantity());
        book.setStatus(Constants.BOOK_STATUS_ONLINE);
        book.setBorrowCount(0);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());

        bookMapper.insert(book);
    }

    @Override
    public void updateBook(Long id, BookDTO dto) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        Book existBook = bookMapper.selectOne(new LambdaQueryWrapper<Book>()
                .eq(Book::getIsbn, dto.getIsbn())
                .ne(Book::getId, id));
        if (existBook != null) {
            throw new BusinessException("ISBN已存在");
        }

        Category category = categoryMapper.selectById(dto.getCategoryId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }

        int quantityDiff = dto.getTotalQuantity() - book.getTotalQuantity();
        int newAvailable = book.getAvailableQuantity() + quantityDiff;

        if (newAvailable < 0) {
            throw new BusinessException("库存不足，无法减少总量");
        }

        BeanUtil.copyProperties(dto, book, "id", "availableQuantity", "status", "borrowCount", "rating", "createdAt");
        book.setAvailableQuantity(newAvailable);
        book.setUpdatedAt(LocalDateTime.now());

        bookMapper.updateById(book);
    }

    @Override
    public void deleteBook(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        if (book.getAvailableQuantity() < book.getTotalQuantity()) {
            throw new BusinessException("该图书有借阅记录，无法删除");
        }

        bookMapper.deleteById(id);
    }

    @Override
    public void updateBookStatus(Long id, Integer status) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        book.setStatus(status);
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);
    }

    @Override
    public String uploadCover(Long id, MultipartFile file) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException("文件名无效");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

        if (!extension.matches("\\.(jpg|jpeg|png|gif)")) {
            throw new BusinessException("只支持jpg、jpeg、png、gif格式的图片");
        }

        String filename = UUID.randomUUID().toString() + extension;
        String coverPath = "covers/" + filename;

        // 确保上传路径以分隔符结尾
        String basePath = uploadPath;
        if (!basePath.endsWith(File.separator)) {
            basePath += File.separator;
        }

        File dir = new File(basePath + "covers");
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new BusinessException("创建上传目录失败");
            }
        }

        File destFile = new File(basePath + coverPath);
        try {
            file.transferTo(destFile);
            System.out.println("文件上传成功: " + destFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        book.setCoverImage("/uploads/" + coverPath);
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);

        return book.getCoverImage();
    }

    @Override
    public IPage<BookVO> searchBooks(Integer page, Integer size, String keyword) {
        return getBookList(page, size, null, keyword, Constants.BOOK_STATUS_ONLINE);
    }

    private BookVO convertToVO(Book book) {
        BookVO vo = new BookVO();
        BeanUtil.copyProperties(book, vo);

        Category category = categoryMapper.selectById(book.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        return vo;
    }

    @Override
    public IPage<BookVO> recommendBooksByCF(Long userId, Integer page, Integer size) {
        // 1：获取目标用户的借阅记录（已借阅的图书ID）
        Set<Long> userBorrowedBookIds = getBorrowedBookIds(userId);
        if (CollectionUtils.isEmpty(userBorrowedBookIds)) {
            // 无借阅历史，返回热门图书（兜底策略）
            return getHotBooks(page, size);
        }

        // 2：构建用户-图书借阅矩阵（用户ID -> 图书ID -> 借阅次数）
        Map<Long, Map<Long, Integer>> userBookMatrix = buildUserBookMatrix();

        // 3：计算目标用户与其他用户的相似度
        Map<Long, Double> userSimilarityMap = calculateUserSimilarity(userId, userBookMatrix);

        // 4：筛选相似度最高的N个用户
        List<Long> similarUserIds = userSimilarityMap.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(SIMILAR_USER_COUNT)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 5：收集相似用户借阅过、目标用户未借阅的图书，计算推荐分数
        Map<Long, Double> bookRecommendScore = calculateBookRecommendScore(
                similarUserIds, userSimilarityMap, userBookMatrix, userBorrowedBookIds);

        // 6：按推荐分数排序，过滤无效图书，分页返回
        return getRecommendBookPage(bookRecommendScore, page, size);
    }

    /**
     * 获取用户已借阅的图书ID
     */
    private Set<Long> getBorrowedBookIds(Long userId) {
        return borrowRecordMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BorrowRecord>()
                                .eq(BorrowRecord::getUserId, userId)
                                .in(BorrowRecord::getStatus,
                                        Constants.BORROW_STATUS_BORROWED,
                                        Constants.BORROW_STATUS_RETURNED)
                ).stream()
                .map(BorrowRecord::getBookId)
                .collect(Collectors.toSet());
    }

    /**
     * 构建用户-图书借阅矩阵
     */
    private Map<Long, Map<Long, Integer>> buildUserBookMatrix() {
        // 查询所有有效借阅记录（排除待审核/拒绝的）
        List<BorrowRecord> allBorrowRecords = borrowRecordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BorrowRecord>()
                        .in(BorrowRecord::getStatus,
                                Constants.BORROW_STATUS_BORROWED,
                                Constants.BORROW_STATUS_RETURNED)
        );

        // 统计每个用户对每本书的借阅次数
        Map<Long, Map<Long, Integer>> userBookMatrix = new HashMap<>();
        for (BorrowRecord record : allBorrowRecords) {
            Long userId = record.getUserId();
            Long bookId = record.getBookId();

            userBookMatrix.putIfAbsent(userId, new HashMap<>());
            Map<Long, Integer> bookCountMap = userBookMatrix.get(userId);
            bookCountMap.put(bookId, bookCountMap.getOrDefault(bookId, 0) + 1);
        }

        // 过滤借阅次数过少的记录（减少噪声）
        userBookMatrix.values().forEach(bookCountMap ->
                bookCountMap.entrySet().removeIf(entry -> entry.getValue() < MIN_BORROW_COUNT)
        );
        // 过滤无有效借阅的用户
        userBookMatrix.entrySet().removeIf(entry -> entry.getValue().isEmpty());

        return userBookMatrix;
    }

    /**
     * 计算目标用户与其他用户的余弦相似度
     */
    private Map<Long, Double> calculateUserSimilarity(Long targetUserId, Map<Long, Map<Long, Integer>> userBookMatrix) {
        Map<Long, Integer> targetUserRatings = userBookMatrix.get(targetUserId);
        if (CollectionUtils.isEmpty(targetUserRatings)) {
            return new HashMap<>();
        }

        Map<Long, Double> similarityMap = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Integer>> entry : userBookMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(targetUserId)) {
                continue; // 跳过自己
            }

            Map<Long, Integer> otherUserRatings = entry.getValue();
            // 计算余弦相似度
            double similarity = calculateCosineSimilarity(targetUserRatings, otherUserRatings);
            if (similarity > 0) { // 只保留正相似的用户
                similarityMap.put(otherUserId, similarity);
            }
        }

        return similarityMap;
    }

    /**
     * 计算两个用户的余弦相似度
     * 公式：相似度 = (A·B) / (|A| * |B|)，其中A·B是点积，|A|是A的模长
     */
    private double calculateCosineSimilarity(Map<Long, Integer> userARatings, Map<Long, Integer> userBRatings) {
        // 找出共同借阅的图书
        Set<Long> commonBookIds = new HashSet<>(userARatings.keySet());
        commonBookIds.retainAll(userBRatings.keySet());

        if (commonBookIds.isEmpty()) {
            return 0.0; // 无共同图书，相似度为0
        }

        // 计算点积
        double dotProduct = 0.0;
        for (Long bookId : commonBookIds) {
            dotProduct += userARatings.get(bookId) * userBRatings.get(bookId);
        }

        // 计算模长
        double normA = Math.sqrt(userARatings.values().stream()
                .mapToDouble(r -> r * r)
                .sum());
        double normB = Math.sqrt(userBRatings.values().stream()
                .mapToDouble(r -> r * r)
                .sum());

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dotProduct / (normA * normB);
    }

    /**
     * 计算图书推荐分数（相似用户相似度 * 借阅次数）
     */
    private Map<Long, Double> calculateBookRecommendScore(
            List<Long> similarUserIds,
            Map<Long, Double> userSimilarityMap,
            Map<Long, Map<Long, Integer>> userBookMatrix,
            Set<Long> userBorrowedBookIds) {

        Map<Long, Double> bookScoreMap = new HashMap<>();
        for (Long similarUserId : similarUserIds) {
            double similarity = userSimilarityMap.get(similarUserId);
            Map<Long, Integer> similarUserBooks = userBookMatrix.get(similarUserId);

            for (Map.Entry<Long, Integer> entry : similarUserBooks.entrySet()) {
                Long bookId = entry.getKey();
                int borrowCount = entry.getValue();

                // 跳过目标用户已借阅的图书
                if (userBorrowedBookIds.contains(bookId)) {
                    continue;
                }

                // 推荐分数 = 相似度 * 借阅次数（加权）
                double score = similarity * borrowCount;
                bookScoreMap.put(bookId, bookScoreMap.getOrDefault(bookId, 0.0) + score);
            }
        }

        return bookScoreMap;
    }

    /**
     * 过滤无效图书，分页返回推荐列表
     */
    private IPage<BookVO> getRecommendBookPage(Map<Long, Double> bookScoreMap, Integer page, Integer size) {
        if (CollectionUtils.isEmpty(bookScoreMap)) {
            // 无推荐结果，返回热门图书
            return getHotBooks(page, size);
        }

        // 按推荐分数降序排序
        List<Long> recommendBookIds = bookScoreMap.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 过滤下架/库存不足的图书
        List<Long> validBookIds = recommendBookIds.stream()
                .filter(bookId -> {
                    Book book = bookMapper.selectById(bookId);
                    return book != null
                            && book.getStatus() == Constants.BOOK_STATUS_ONLINE
                            && book.getAvailableQuantity() > 0;
                })
                .collect(Collectors.toList());

        // 分页处理
        Page<BookVO> resultPage = new Page<>(page, size);
        int start = (page - 1) * size;
        int end = Math.min(start + size, validBookIds.size());

        if (start >= validBookIds.size()) {
            resultPage.setRecords(new ArrayList<>());
            resultPage.setTotal(0);
            return resultPage;
        }

        // 查询分页后的图书VO
        List<Long> pageBookIds = validBookIds.subList(start, end);
        List<BookVO> bookVOs = pageBookIds.stream()
                .map(this::getBookById)
                .collect(Collectors.toList());

        resultPage.setRecords(bookVOs);
        resultPage.setTotal(validBookIds.size());
        return resultPage;
    }

    /**
     * 兜底策略：返回热门图书（按借阅次数排序）
     */
    private IPage<BookVO> getHotBooks(Integer page, Integer size) {
        Page<Book> bookPage = new Page<>(page, size);
        // 查询上架且有库存的热门图书（按借阅次数降序）
        List<Book> hotBooks = bookMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Book>()
                        .eq(Book::getStatus, Constants.BOOK_STATUS_ONLINE)
                        .gt(Book::getAvailableQuantity, 0)
                        .orderByDesc(Book::getBorrowCount)
        );

        // 分页处理
        Page<BookVO> resultPage = new Page<>(page, size);
        int start = (page - 1) * size;
        int end = Math.min(start + size, hotBooks.size());

        if (start >= hotBooks.size()) {
            resultPage.setRecords(new ArrayList<>());
            resultPage.setTotal(0);
            return resultPage;
        }

        List<BookVO> bookVOs = hotBooks.subList(start, end).stream()
                .map(book -> this.getBookById(book.getId()))
                .collect(Collectors.toList());

        resultPage.setRecords(bookVOs);
        resultPage.setTotal(hotBooks.size());
        return resultPage;
    }

    @Override
    public String upload( MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException("文件名无效");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

        if (!extension.matches("\\.(jpg|jpeg|png|gif)")) {
            throw new BusinessException("只支持jpg、jpeg、png、gif格式的图片");
        }

        String filename = UUID.randomUUID().toString() + extension;
        String coverPath = "covers/" + filename;

        // 确保上传路径以分隔符结尾
//        String basePath = uploadPath;
//        if (!basePath.endsWith(File.separator)) {
//            basePath += File.separator;
//        }
        String basePath = System.getProperty("user.dir")+"/uploads/";

        File dir = new File(basePath + "covers");
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new BusinessException("创建上传目录失败");
            }
        }

        File destFile = new File(basePath + coverPath);
        try {
            file.transferTo(destFile);
            System.out.println("文件上传成功: " + destFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
        String path = "/uploads/" + coverPath;
        return path;
    }
}

