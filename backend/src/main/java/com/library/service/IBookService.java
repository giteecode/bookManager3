package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.BookDTO;
import com.library.vo.BookVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图书服务接口
 */
public interface IBookService {

    /**
     * 获取图书列表
     */
    IPage<BookVO> getBookList(Integer page, Integer size, Long categoryId, String keyword, Integer status);

    /**
     * 根据ID获取图书详情
     */
    BookVO getBookById(Long id);

    /**
     * 添加图书
     */
    void addBook(BookDTO dto);

    /**
     * 更新图书信息
     */
    void updateBook(Long id, BookDTO dto);

    /**
     * 删除图书
     */
    void deleteBook(Long id);

    /**
     * 更新图书状态
     */
    void updateBookStatus(Long id, Integer status);

    /**
     * 上传图书封面
     */
    String uploadCover(Long id, MultipartFile file);

    /**
     * 搜索图书
     */
    IPage<BookVO> searchBooks(Integer page, Integer size, String keyword);

    /**
     * 基于协同过滤的个性化书籍推荐
     * @param userId 目标用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 推荐书籍列表
     */
    IPage<BookVO> recommendBooksByCF(Long userId, Integer page, Integer size);

    /**
     * 上传图片
     */
    String upload(MultipartFile file);
}

