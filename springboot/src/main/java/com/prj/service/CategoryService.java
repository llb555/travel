package com.prj.service;


import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Category;
import com.prj.exception.CustomerException;
import com.prj.mapper.CategoryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Resource
    CategoryMapper categoryMapper;
    public void add(Category category) {
        categoryMapper.insert(category);
    }

    public List<Category> selectAll(Category category){
        return categoryMapper.selectAll(category);
    }


    public PageInfo<Category> selectPage(Integer pageNum, Integer pageSize,Category category) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> List = categoryMapper.selectAll(category);
        return PageInfo.of(List);
    }

    public void update(Category category) {
        categoryMapper.updateById(category);
    }

    public void deleteById(Integer id) {
        categoryMapper.deleteById(id);
    }



}