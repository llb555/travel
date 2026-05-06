package com.prj.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Account;
import com.prj.entity.Admin;
import com.prj.entity.User;
import com.prj.exception.CustomerException;
import com.prj.mapper.UserMapper;
import com.prj.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Resource
    UserMapper userMapper;
    public void add(User user) {
        User dbuser=userMapper.selectByUsername(user.getUsername());
        if(dbuser!=null){
            throw new CustomerException("账号已存在");
        }
        if(StrUtil.isBlank(user.getPassword())){
            user.setPassword("123456");//默认密码
        }
        if(StrUtil.isBlank(user.getName())){
            user.setName(user.getUsername());
        }
        user.setRole("USER");
        userMapper.insert(user);
    }
    public String user(String name) {
        if("user".equals(name)){
            return "user";
        }
        else{
            throw new CustomerException("账号或密码错误");
    }
    }
    public List<User> selectAll(User user){
        return userMapper.selectAll(user);
    }


    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize,User user) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> List = userMapper.selectAll(user);
        return PageInfo.of(List);
    }
    
    public void update(User user) {
        userMapper.updateById(user);
    }
    
    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }
    
    public void deleteBatch(List<Integer> ids) {
        userMapper.deleteBatch(ids);
    }

    public User login(Account account) {

        User dbUser = userMapper.selectByUsername(account.getUsername());
        if(dbUser == null) {
            // 如果没查到，再单独检查用户名是否存在
            throw new CustomerException("账号不存在");
        }
        if(!dbUser.getPassword().equals(account.getPassword())) {
            throw new CustomerException("账号或密码错误");
        }
        String token = TokenUtils.createToken(dbUser.getId()+ "-"+"USER",dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    public void register(User user) {
        this.add(user);
    }

    public User selectById(String id) {
        return userMapper.selectById(id);
    }

    public void updatePassword(Account account) {
        if(!account.getNewPassword().equals(account.getNew2Password())){
            throw new CustomerException("500","两次输入的密码不一致");
        }
        Account currentUser=TokenUtils.getCurrentUser();
        if(!account.getPassword().equals(currentUser.getPassword())){
            throw new CustomerException("500","原密码错误");
        }
        User user=userMapper.selectById(currentUser.getId().toString());
        user.setPassword(account.getNewPassword());
        userMapper.updateById(user);
    }
}