package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductMapper {
    @Select("select * from steam_db01.product where category_id = #{categoryId}")
    List<Product> selectProductByCategoryId(@Param("categoryId") Integer categoryId);
}
