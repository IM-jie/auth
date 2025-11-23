package com.auth.permission.mapper;

import com.auth.permission.entity.Organization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrganizationMapper {
    Organization selectById(@Param("id") Long id);
    List<Long> selectChildrenIds(@Param("parentId") Long parentId);
    List<Long> selectAllChildrenIdsByPath(@Param("orgPath") String orgPath);
    List<Organization> selectByPathPrefix(@Param("orgPath") String orgPath);
}

