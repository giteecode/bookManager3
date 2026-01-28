package com.library.service;

import com.library.dto.CategoryDTO;
import com.library.vo.CategoryVO;

import java.util.List;

/**
 * 分类服务接口
 */
public interface ICategoryService {
    
    /**
     * 获取分类树
     */
    List<CategoryVO> getCategoryTree();
    
    /**
     * 获取所有分类
     */
    List<CategoryVO> getAllCategories();
    
    /**
     * 添加分类
     */
    void addCategory(CategoryDTO dto);
    
    /**
     * 更新分类
     */
    void updateCategory(Long id, CategoryDTO dto);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
}

