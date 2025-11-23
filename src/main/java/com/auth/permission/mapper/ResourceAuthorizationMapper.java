package com.auth.permission.mapper;

import com.auth.permission.entity.ResourceAuthorization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ResourceAuthorizationMapper {
    int insert(ResourceAuthorization authorization);
    int deleteById(@Param("id") Long id);
    int deleteByResourceId(@Param("resourceId") Long resourceId);
    List<ResourceAuthorization> selectByResourceAndSubject(
        @Param("resourceId") Long resourceId,
        @Param("subjectType") String subjectType,
        @Param("subjectId") Long subjectId,
        @Param("action") String action
    );
    List<ResourceAuthorization> selectEffectiveByResourceAndAction(
        @Param("resourceId") Long resourceId,
        @Param("action") String action
    );
    List<ResourceAuthorization> selectByUserAndResource(
        @Param("userId") Long userId,
        @Param("orgIds") List<Long> orgIds,
        @Param("groupIds") List<Long> groupIds,
        @Param("resourceId") Long resourceId,
        @Param("action") String action
    );
    List<String> selectAuthorizedResourceKeys(
        @Param("userId") Long userId,
        @Param("orgIds") List<Long> orgIds,
        @Param("groupIds") List<Long> groupIds,
        @Param("resourceType") String resourceType,
        @Param("action") String action
    );
    List<ResourceAuthorization> selectList(com.auth.permission.dto.AuthorizationQueryDTO query);
    int countList(com.auth.permission.dto.AuthorizationQueryDTO query);
    ResourceAuthorization selectById(@Param("id") Long id);
    int update(ResourceAuthorization authorization);
}

