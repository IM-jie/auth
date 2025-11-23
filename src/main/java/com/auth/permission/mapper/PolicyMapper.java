package com.auth.permission.mapper;

import com.auth.permission.entity.Policy;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface PolicyMapper {
    List<Policy> selectAll();
    Policy selectById(Long id);
}

