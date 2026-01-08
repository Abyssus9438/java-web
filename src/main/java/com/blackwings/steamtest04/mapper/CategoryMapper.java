package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Select("select * from steam_db01.category")
    List<Category> selectAllCategory();

    @Select("select * from steam_db01.category where id = #{id}")
    Category selectCategoryById(@Param("id") Integer id);
}
