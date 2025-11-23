package com.auth.permission.mapper;

import com.auth.permission.entity.DataAuthorization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DataAuthorizationMapper {
    int insert(DataAuthorization authorization);
    int deleteById(@Param("id") Long id);
    int deleteByResourceId(@Param("resourceId") Long resourceId);
    List<DataAuthorization> selectByResourceAndSubject(
        @Param("resourceId") Long resourceId,
        @Param("subjectType") String subjectType,
        @Param("subjectId") Long subjectId
    );
    List<DataAuthorization> selectEffectiveByResource(
        @Param("resourceId") Long resourceId
    );
    List<DataAuthorization> selectByUserAndResource(
        @Param("userId") Long userId,
        @Param("orgIds") List<Long> orgIds,
        @Param("groupIds") List<Long> groupIds,
        @Param("resourceId") Long resourceId
    );
    List<DataAuthorization> selectList(com.auth.permission.dto.AuthorizationQueryDTO query);
    int countList(com.auth.permission.dto.AuthorizationQueryDTO query);
    DataAuthorization selectById(@Param("id") Long id);
    int update(DataAuthorization authorization);
}

