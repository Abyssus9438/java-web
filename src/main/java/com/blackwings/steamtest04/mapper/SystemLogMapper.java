package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.entity.SystemLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SystemLogMapper {
    
    @Insert("INSERT INTO system_log (user_id, username, action, description, ip, created_at) " +
            "VALUES (#{log.userId}, #{log.username}, #{log.action}, #{log.description}, #{log.ip}, #{log.createdAt})")
    int insertLog(@Param("log") SystemLog log);
}