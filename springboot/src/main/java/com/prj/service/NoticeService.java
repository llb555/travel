package com.prj.service;


import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Account;
import com.prj.entity.Notice;
import com.prj.exception.CustomerException;
import com.prj.mapper.NoticeMapper;
import com.prj.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {
    @Resource
    NoticeMapper noticeMapper;
    public void add(Notice notice) {
        notice.setTime(DateUtil.now());
        noticeMapper.insert(notice);
    }
    public String notice(String name) {
        if("notice".equals(name)){
            return "notice";
        }
        else{
            throw new CustomerException("账号或密码错误");
    }
    }
    public List<Notice> selectAll(Notice notice){
        return noticeMapper.selectAll(notice);
    }


    public PageInfo<Notice> selectPage(Integer pageNum, Integer pageSize,Notice notice) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> List = noticeMapper.selectAll(notice);
        return PageInfo.of(List);
    }

    public void update(Notice notice) {
        noticeMapper.updateById(notice);
    }

    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
    }



}