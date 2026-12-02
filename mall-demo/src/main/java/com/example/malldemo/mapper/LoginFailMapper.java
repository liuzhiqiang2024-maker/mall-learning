package com.example.malldemo.mapper;

import com.example.malldemo.entity.LoginFail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LoginFailMapper {
    LoginFail findByUsername(@Param("username") String username);
    int increaseFailCount(@Param("username") String username);
    int lockIfReached(@Param("username") String username,
                      @Param("maxFail") int maxFail,
                      @Param("minutes")int minutes);
    int clear(@Param("username")String username);
}
