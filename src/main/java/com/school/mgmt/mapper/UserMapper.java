package com.school.mgmt.mapper;

import com.school.mgmt.entity.User;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

public interface UserMapper {

    User findByUsername(String username);

    User findById(Integer userId);

    int updateLastLoginAt(@Param("userId") Integer userId, @Param("loginAt") LocalDateTime loginAt);

    int updatePassword(@Param("userId") Integer userId, @Param("passwordHash") String passwordHash);
}
