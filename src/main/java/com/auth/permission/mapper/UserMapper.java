package com.auth.permission.mapper;

import com.auth.permission.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    User selectById(@Param("id") Long id);
    List<Long> selectOrgIdsByUserId(@Param("userId") Long userId);
    List<Long> selectGroupIdsByUserId(@Param("userId") Long userId);
}

