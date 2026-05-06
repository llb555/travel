package com.prj.service;


import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Account;
import com.prj.entity.Apply;
import com.prj.exception.CustomerException;
import com.prj.mapper.ApplyMapper;
import com.prj.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplyService {
    @Resource
    ApplyMapper applyMapper;
    public void add(Apply apply) {
        Account currentUser= TokenUtils.getCurrentUser();
        apply.setUserId(currentUser.getId());
        apply.setTime(DateUtil.now());
        apply.setStatus("待审核");
        applyMapper.insert(apply);
    }
    public List<Apply> selectAll(Apply apply){
        return applyMapper.selectAll(apply);
    }


    public PageInfo<Apply> selectPage(Integer pageNum, Integer pageSize,Apply apply) {
        Account currentUser= TokenUtils.getCurrentUser();
        if("USER".equals(currentUser.getRole())){
            apply.setUserId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Apply> List = applyMapper.selectAll(apply);
        return PageInfo.of(List);
    }

    public void update(Apply apply) {
        applyMapper.updateById(apply);
    }

    public void deleteById(Integer id) {
        applyMapper.deleteById(id);
    }



}