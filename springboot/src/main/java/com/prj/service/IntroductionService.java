package com.prj.service;


import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HtmlUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Account;
import com.prj.entity.Category;
import com.prj.entity.Introduction;
import com.prj.entity.User;
import com.prj.exception.CustomerException;
import com.prj.mapper.CategoryMapper;
import com.prj.mapper.IntroductionMapper;
import com.prj.mapper.UserMapper;
import com.prj.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntroductionService {
    @Resource
    IntroductionMapper introductionMapper;
    @Resource
    CategoryMapper categoryMapper;
    @Resource
    UserMapper userMapper;
    public void add(Introduction introduction) {
        Account currentUser= TokenUtils.getCurrentUser();
        introduction.setUserId(currentUser.getId());
        introduction.setTime(DateUtil.now());
        introductionMapper.insert(introduction);
    }

    public List<Introduction> selectAll(Introduction introduction){
        List< Introduction> introductions = introductionMapper.selectAll(introduction);
       for(Introduction dbintroduction : introductions){
           dbintroduction.setDescription(HtmlUtil.cleanHtmlTag(dbintroduction.getContent()));
       }
       return introductions;
    }

    public PageInfo<Introduction> selectPage(Integer pageNum, Integer pageSize,Introduction introduction) {
        PageHelper.startPage(pageNum, pageSize);
        List<Introduction> List = introductionMapper.selectAll(introduction);
        for (Introduction dbintroduction : List) {
            Integer categoryId = dbintroduction.getCategoryId();
            Integer userId = dbintroduction.getUserId();
            Category category = categoryMapper.selectById(categoryId);
            User user = userMapper.selectById(userId.toString());
            if(ObjectUtil.isEmpty(category)){
                dbintroduction.setCategoryTitle(category.getTitle());
            }else {
                dbintroduction.setUserName(user.getName());
            }
        }
        return PageInfo.of(List);
    }

    public void update(Introduction introduction) {
        // 更新时不修改发布时间
        introductionMapper.updateById(introduction);
    }

    public void deleteById(Integer id) {
        introductionMapper.deleteById(id);
    }


    public Introduction selectById(Integer id) {
        Introduction dbintroduction = introductionMapper.selectById(id);
        Integer categoryId = dbintroduction.getCategoryId();
        Integer userId = dbintroduction.getUserId();
        Category category = categoryMapper.selectById(categoryId);
        User user = userMapper.selectById(userId.toString());
        if(ObjectUtil.isNotEmpty(category)){
            dbintroduction.setCategoryTitle(category.getTitle());
        }
        if(ObjectUtil.isNotEmpty(user)){
            dbintroduction.setUserName(user.getName());
            dbintroduction.setUserAvatar(user.getAvatar());
        }
        return dbintroduction;
    }


}