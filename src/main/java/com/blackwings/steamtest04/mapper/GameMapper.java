package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.dto.GameDTO;
import com.blackwings.steamtest04.entity.Game;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GameMapper {
    @Select("SELECT * FROM steam_db01.game ORDER BY RAND() LIMIT 4;")
    List<Game> findRandom();

    @Select("select * from steam_db01.game where id = #{id}")
    Game findGameById(@Param("id") Integer id);

    @Select("    select \n " +
            "    steam_db01.game.id as id,\n" +
            "    steam_db01.game.name as name,\n" +
            "    steam_db01.game.img as img,\n" +
            "    steam_db01.game.price as price,\n " +
            "    steam_db01.game.short_description as short_description,\n" +
            "    steam_db01.game.introduction as introduction,\n" +
            "    -- 小类表的名称（起别名区分）\n" +
            "    steam_db01.product.name as product_name,\n" +
            "    -- 大类表的名称（起别名区分）\n" +
            "    steam_db01.category.name as category_name\n" +
            "    FROM steam_db01.game\n" +
            "    LEFT JOIN steam_db01.product ON steam_db01.game.product_id = steam_db01.product.id\n" +
            "    LEFT JOIN steam_db01.category ON steam_db01.product.category_id = steam_db01.category.id\n" +
            "    WHERE steam_db01.game.name = #{name}")
    GameDTO findGameAllByName(@Param("name") String name);

    // 新增：根据ID查找完整游戏信息
    @Select("    select \n " +
            "    steam_db01.game.id as id,\n" +
            "    steam_db01.game.name as name,\n" +
            "    steam_db01.game.img as img,\n" +
            "    steam_db01.game.price as price,\n " +
            "    steam_db01.game.short_description as short_description,\n" +
            "    steam_db01.game.introduction as introduction,\n" +
            "    steam_db01.product.name as product_name,\n" +
            "    steam_db01.category.name as category_name\n" +
            "    FROM steam_db01.game\n" +
            "    LEFT JOIN steam_db01.product ON steam_db01.game.product_id = steam_db01.product.id\n" +
            "    LEFT JOIN steam_db01.category ON steam_db01.product.category_id = steam_db01.category.id\n" +
            "    WHERE steam_db01.game.id = #{id}")
    GameDTO findGameAllById(@Param("id") Integer id);

    // 搜索游戏
    @Select("SELECT * FROM steam_db01.game WHERE name LIKE #{keyword} OR short_description LIKE #{keyword} ORDER BY name LIMIT 20")
    List<Game> searchGames(@Param("keyword") String keyword);

    // 获取搜索建议
    @Select("SELECT id, name, img, price FROM steam_db01.game WHERE name LIKE #{keyword} ORDER BY name LIMIT 10")
    List<Game> getSuggestions(@Param("keyword") String keyword);

    @Select("select * from steam_db01.game where product_id = #{productId}")
    List<Game> selectGamesByProductId(@Param("productId") Integer productId);

    @Select("select g.* from steam_db01.game g " +
            "join steam_db01.product p on g.product_id = p.id " +
            "where p.category_id = #{categoryId}")
    List<Game> selectGamesByCategoryId(@Param("categoryId") Integer categoryId);
 }