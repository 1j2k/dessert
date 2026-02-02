package com.hsxy.security.mapper;

import com.hsxy.security.entity.AppUserDetails;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AppUserMapper {
    @Select("select  * from t_user where username=#{username}")
    AppUserDetails selectUserByUsername(String username);

}
