package com.prj.controller;
import com.prj.entity.Account;
import com.prj.entity.Admin;
import com.prj.entity.User;
import com.prj.service.AdminService;
import com.prj.service.UserService;
import jakarta.annotation.Resource;
import com.prj.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.prj.exception.CustomerException;
@RestController
public class WebController {
    @Resource
    AdminService adminService;
    @Resource
    UserService userService;
    @GetMapping("/hello")
    public Result hello() {

        return Result.success("Hello World!");
    }
    @GetMapping("/admin")
    public Result admin(String name) {
        String admin = adminService.admin(name);
        return Result.success(admin);
    }
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account dbAccount = null;
        if("ADMIN".equals(account.getRole())){
            dbAccount = adminService.login(account);
        }else if("USER".equals(account.getRole())){
            dbAccount = userService.login(account);
        }else{
            throw new CustomerException("Invalid role!");
        }
        return Result.success(dbAccount);
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        userService.register(user);
        return Result.success(user);
    }
    @PostMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account){
        if("ADMIN".equals(account.getRole())){
            adminService.updatePassword(account);
        }
        if("USER".equals(account.getRole())){
            userService.updatePassword(account);
        }
        return Result.success();
    }
}
