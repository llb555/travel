package com.prj.service;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.prj.entity.Account;
import com.prj.mapper.AdminMapper;
import com.prj.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.prj.exception.CustomerException;
import com.prj.entity.Admin;
import java.util.List;
@Service
public class AdminService {
    @Resource
    AdminMapper adminMapper;
    public void add(Admin admin) {
        Admin dbadmin=adminMapper.selectByUsername(admin.getUsername());
        if(dbadmin!=null){
            throw new CustomerException("账号已存在");
        }
        if(StrUtil.isBlank(admin.getPassword())){
            admin.setPassword("123456");//默认密码
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }
    public String admin(String name) {
        if("admin".equals(name)){
            return "admin";
        }
        else{
            throw new CustomerException("账号或密码错误");
    }
    }
    public List<Admin> selectAll(Admin admin){
        return adminMapper.selectAll(admin);
    }


    public PageInfo<Admin> selectPage(Integer pageNum, Integer pageSize,Admin admin) {
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> List = adminMapper.selectAll(admin);
        return PageInfo.of(List);
    }
    
    public void update(Admin admin) {
        adminMapper.updateById(admin);
    }
    
    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }
    
    public void deleteBatch(List<Integer> ids) {
        adminMapper.deleteBatch(ids);
    }
    public Admin selectById(String id) {
        return adminMapper.selectById(id);
    }
    public Admin login(Account account) {

        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
        if(dbAdmin == null) {
            // 如果没查到，再单独检查用户名是否存在
            throw new CustomerException("账号不存在");
        }
        if(!dbAdmin.getPassword().equals(account.getPassword())) {
            throw new CustomerException("账号或密码错误");
        }
        String token = TokenUtils.createToken(dbAdmin.getId()+ "-"+"ADMIN",dbAdmin.getPassword());
        dbAdmin.setToken(token);
        return dbAdmin;
    }


    public void updatePassword(Account account) {
        if(!account.getNewPassword().equals(account.getNew2Password())){
            throw new CustomerException("500","两次输入的密码不一致");
        }
        Account currentUser=TokenUtils.getCurrentUser();
        if(!account.getPassword().equals(currentUser.getPassword())){
            throw new CustomerException("500","原密码错误");
        }
        Admin admin=adminMapper.selectById(currentUser.getId().toString());
        admin.setPassword(account.getNewPassword());
        adminMapper.updateById(admin);
    }
}