package com.prj.mapper;
import com.prj.entity.Admin;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;

@Mapper
public interface AdminMapper {
    List<Admin> selectAll(Admin admin);


    void insert(Admin admin);
    @Select("select * from `admin` where username = #{username}")
    Admin selectByUsername(String username);
    
    void updateById(Admin admin);
    
    @Delete("delete from `admin` where id = #{id}")
    void deleteById(Integer id);
    
    void deleteBatch(List<Integer> ids);
    
    // 添加根据用户名和密码查询的方法
    @Select("select * from `admin` where username = #{username} and password = #{password}")
    Admin selectByUsernameAndPassword(Admin admin);

    @Select("select * from `admin` where id = #{id}")
    Admin selectById(String id);
}