package com.prj.mapper;

import com.prj.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {
    List<User> selectAll(User user);


    void insert(User user);
    @Select("select * from `user` where username = #{username}")
    User selectByUsername(String username);
    
    void updateById(User user);
    
    @Delete("delete from `user` where id = #{id}")
    void deleteById(Integer id);
    
    void deleteBatch(List<Integer> ids);
    
    // 添加根据用户名和密码查询的方法
    @Select("select * from `user` where username = #{username} and password = #{password}")
    User selectByUsernameAndPassword(User user);

    @Select("select * from `user` where id = #{id}")
    User selectById(String id);
}