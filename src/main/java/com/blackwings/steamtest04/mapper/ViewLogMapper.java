package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.dto.ViewLogDTO;
import com.blackwings.steamtest04.entity.Account;
import com.blackwings.steamtest04.entity.Game;
import com.blackwings.steamtest04.entity.ViewLog;
import org.apache.ibatis.annotations.*;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Mapper
public interface ViewLogMapper {
    @Insert("INSERT INTO steam_db01.user_view_log (user_id, game_id) " +
            "VALUES (#{userId},#{gameId})")
    boolean insertLogView(ViewLogDTO viewLogDTO);

    @Select("select * from steam_db01.user_view_log where user_id = #{userId}")
    List<ViewLog> selectLogView(@Param("userId") Integer userId);

    @Select("select * from steam_db01.game where id = #{Id}")
    Game selectGameById(@Param("Id") Integer Id);

    @Delete("delete from steam_db01.user_view_log where id = #{id}")
    void deleteLogById(@Param("id") Integer Id);

    @Delete("delete from steam_db01.user_view_log where user_id = #{user_id}")
    void deleteLogByUserId(@Param("user_id") Integer userId);
}
