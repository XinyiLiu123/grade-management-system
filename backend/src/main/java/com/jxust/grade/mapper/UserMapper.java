package com.jxust.grade.mapper;

import com.jxust.grade.entity.User;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper
 */
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    int insert(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateRealName(@Param("id") Long id, @Param("realName") String realName);

    int updateLastLogin(@Param("id") Long id);

    int deleteById(@Param("id") Long id);

    int countByUsername(@Param("username") String username);
}
