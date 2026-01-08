package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.dto.LibraryDTO;
import com.blackwings.steamtest04.entity.Library;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LibraryMapper {
    @Insert("INSERT INTO steam_db01.library(user_id, game_id, purchase_price) VALUES (#{userId},#{gameId},#{purchasePrice})")
    Integer addLibrary(LibraryDTO libraryDTO);

    @Select("SELECT COUNT(*) FROM steam_db01.library WHERE user_id = #{userId} AND game_id = #{gameId}")
    Integer checkGameOwnership(@Param("userId") Integer userId, @Param("gameId") Integer gameId);

    @Select("SELECT * FROM steam_db01.library WHERE user_id = #{userId}")
    List<Library> getUserLibrary(@Param("userId") Integer userId);
}

