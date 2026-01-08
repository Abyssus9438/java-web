package com.blackwings.steamtest04.service;

import com.blackwings.steamtest04.entity.Category;
import com.blackwings.steamtest04.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    public List<Category> findAllCategory(){
        return categoryMapper.selectAllCategory();
    }

    public Category findCategoryById(Integer id){
        System.out.println(categoryMapper.selectCategoryById(id));
        return categoryMapper.selectCategoryById(id);
    }
}
