package com.blackwings.steamtest04.mapper;

import com.blackwings.steamtest04.entity.Account;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AccountMapper {

    @Select("SELECT * FROM steam_db01.account WHERE username = #{username} AND status = 1")
    Account findByUsername(@Param("username") String username);

    @Select("SELECT * FROM steam_db01.account WHERE id = #{id} AND status = 1")
    Account findById(@Param("id") Integer id);

    @Select("SELECT * FROM steam_db01.account WHERE username = #{username} AND password = #{password} AND status = 1")
    Account findByUsernameAndPassword(@Param("username") String username, @Param("password") String password);

    @Insert("INSERT INTO steam_db01.account (username, password, name, phone, avatar, created_time, updated_time, status) " +
            "VALUES (#{username}, #{password}, #{name}, #{phone}, #{avatar}, NOW(), NOW(), 1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Account account);

    @Update("UPDATE steam_db01.account SET password = #{password}, updated_time = NOW() WHERE id = #{id}")
    int updatePassword(Account account);

    @Select("SELECT COUNT(*) FROM steam_db01.account WHERE username = #{username}")
    int countByUsername(@Param("username") String username);

    @Select("SELECT COUNT(*) FROM steam_db01.account WHERE phone = #{phone}")
    int countByPhone(@Param("phone") String phone);

    // 新增：更新用户基本信息（不包括密码）
    @Update("UPDATE steam_db01.account SET name = #{name}, email = #{email}, phone = #{phone}, " +
            "address = #{address}, city = #{city}, state = #{state}, avatar = #{avatar}, " +
            "updated_time = NOW() WHERE id = #{id}")
    int updateUserInfo(Account account);

    // 新增：检查邮箱是否已被其他用户使用
    @Select("SELECT COUNT(*) FROM steam_db01.account WHERE email = #{email} AND id != #{id}")
    int countByEmailExcludingUser(@Param("email") String email, @Param("id") Integer id);

    // 新增：检查手机号是否已被其他用户使用
    @Select("SELECT COUNT(*) FROM steam_db01.account WHERE phone = #{phone} AND id != #{id}")
    int countByPhoneExcludingUser(@Param("phone") String phone, @Param("id") Integer id);
}