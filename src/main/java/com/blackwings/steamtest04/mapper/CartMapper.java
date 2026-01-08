package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.entity.Game;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CartMapper {

    @Insert("INSERT INTO steam_db01.cart (user_id, game_id) VALUES (#{userId}, #{gameId})")
    void insertCart(@Param("userId") Integer userId, @Param("gameId") Integer gameId);

    @Select("SELECT COUNT(*) FROM steam_db01.cart WHERE user_id = #{userId} AND game_id = #{gameId}")
    int countByUserIdAndGameId(@Param("userId") Integer userId, @Param("gameId") Integer gameId);

    @Select("SELECT g.* FROM steam_db01.cart c " +
            "JOIN steam_db01.game g ON c.game_id = g.id " +
            "WHERE c.user_id = #{userId}")
    List<Game> getAllCartByUserId(@Param("userId") Integer userId);

    @Delete("DELETE FROM steam_db01.cart WHERE user_id = #{userId} and game_id = #{gameId}")
    void deleteCartById(@Param("userId") Integer userId, @Param("gameId") Integer gameId);
}