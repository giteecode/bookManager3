package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.dto.CategoryDTO;
import com.library.entity.Book;
import com.library.entity.Category;
import com.library.mapper.BookMapper;
import com.library.mapper.CategoryMapper;
import com.library.service.ICategoryService;
import com.library.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements ICategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Override
    public List<CategoryVO> getCategoryTree() {
        List<Category> allCategories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        
        return buildTree(allCategories, 0L);
    }
    
    @Override
    public List<CategoryVO> getAllCategories() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        
        return categories.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public void addCategory(CategoryDTO dto) {
        if (dto.getParentId() != null && dto.getParentId() != 0) {
            Category parent = categoryMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
        }
        
        Category category = new Category();
        BeanUtil.copyProperties(dto, category);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        
        categoryMapper.insert(category);
    }
    
    @Override
    public void updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        if (dto.getParentId() != null && dto.getParentId() != 0) {
            if (dto.getParentId().equals(id)) {
                throw new BusinessException("不能设置自己为父分类");
            }
            
            Category parent = categoryMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
        }
        
        BeanUtil.copyProperties(dto, category, "id", "createdAt");
        category.setUpdatedAt(LocalDateTime.now());
        
        categoryMapper.updateById(category);
    }
    
    @Override
    public void deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        Long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                .eq(Book::getCategoryId, id));
        if (bookCount > 0) {
            throw new BusinessException("该分类下有图书，无法删除");
        }
        
        Long childCount = categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        
        categoryMapper.deleteById(id);
    }
    
    private List<CategoryVO> buildTree(List<Category> categories, Long parentId) {
        List<CategoryVO> tree = new ArrayList<>();
        
        for (Category category : categories) {
            if (category.getParentId().equals(parentId)) {
                CategoryVO vo = convertToVO(category);
                vo.setChildren(buildTree(categories, category.getId()));
                tree.add(vo);
            }
        }
        
        return tree;
    }
    
    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtil.copyProperties(category, vo);
        return vo;
    }
}

