package com.prj.mapper;

import com.prj.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {
    List<Category> selectAll(Category category);


    void insert(Category category);

    void updateById(Category category);
    
    @Delete("delete from `category` where id = #{id}")
    void deleteById(Integer id);

    @Select("select * from `category` where id = #{categoryId}")
    Category selectById(Integer categoryId);
}