package com.hsxy.dessert.mapper;

import com.hsxy.dessert.security.AppGrantedAuthority;
import com.hsxy.dessert.security.AppUserDetails;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AppUserMapper {
    // 原有：根据用户名查询用户（适配t_user表）
    @Select("SELECT id, username, password, active FROM t_user " +
            "WHERE username = #{username} AND active = 1")
    AppUserDetails selectUserByUsername(String username);

    // 原有：查询用户权限（适配t_user_role + t_role表）
    @Select("SELECT role as authority FROM t_user_role ur " +
            "LEFT JOIN t_role r ON ur.role_id = r.id " +
            "WHERE user_id=#{userId}")
    List<AppGrantedAuthority> selectUserAuthorities(Integer userId);

    // 原有：注册用户（插入t_user表）
    @Insert("insert into t_user(username,password,active) values(#{username},#{password},1)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(AppUserDetails appUserDetails);

    // 原有：为用户分配角色（插入t_user_role表）
    @Insert("insert into t_user_role(user_id,role_id) values(#{userId},#{roleId})")
    int addRole(int userId, int roleId);

    // 新增：统计用户名数量（检查是否已存在）
    @Select("SELECT COUNT(1) FROM t_user WHERE username = #{username}")
    Integer countByUsername(String username);
}