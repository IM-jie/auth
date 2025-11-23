package com.auth.permission.mapper;

import com.auth.permission.entity.Resource;
import com.auth.permission.dto.ResourceQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ResourceMapper {
    Resource selectByKey(@Param("resourceKey") String resourceKey);
    Resource selectById(@Param("id") Long id);
    List<Resource> selectList(ResourceQueryDTO query);
    int countList(ResourceQueryDTO query);
    int insert(Resource resource);
    int update(Resource resource);
    int deleteById(@Param("id") Long id);
}

