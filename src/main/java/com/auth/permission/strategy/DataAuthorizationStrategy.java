package com.auth.permission.strategy;

import com.auth.permission.common.Constants;
import com.auth.permission.dto.AuthorizationDTO;
import com.auth.permission.entity.DataAuthorization;
import com.auth.permission.mapper.DataAuthorizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 数据权限授权策略
 * 处理数据权限的创建、更新、删除
 */
@Component
public class DataAuthorizationStrategy implements AuthorizationStrategy {
    
    @Autowired
    private DataAuthorizationMapper dataAuthorizationMapper;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public String getAuthType() {
        return Constants.AUTH_TYPE_DATA;
    }
    
    @Override
    public Object createAuthorization(AuthorizationDTO dto) {
        DataAuthorization auth = new DataAuthorization();
        auth.setResourceId(dto.getResourceId());
        auth.setSubjectType(dto.getSubjectType());
        auth.setSubjectId(dto.getSubjectId());
        auth.setDataScopeType(dto.getDataScopeType());
        auth.setDataScopeValue(dto.getDataScopeValue());
        auth.setEffectiveTime(parseDateTime(dto.getEffectiveTime()));
        auth.setExpireTime(parseDateTime(dto.getExpireTime()));
        auth.setCreatorId(dto.getOperatorId());
        
        dataAuthorizationMapper.insert(auth);
        return auth;
    }
    
    @Override
    public Object updateAuthorization(AuthorizationDTO dto) {
        DataAuthorization auth = dataAuthorizationMapper.selectById(dto.getId());
        if (auth == null) {
            throw new RuntimeException("授权记录不存在");
        }
        
        auth.setResourceId(dto.getResourceId());
        auth.setSubjectType(dto.getSubjectType());
        auth.setSubjectId(dto.getSubjectId());
        auth.setDataScopeType(dto.getDataScopeType());
        auth.setDataScopeValue(dto.getDataScopeValue());
        auth.setEffectiveTime(parseDateTime(dto.getEffectiveTime()));
        auth.setExpireTime(parseDateTime(dto.getExpireTime()));
        
        dataAuthorizationMapper.update(auth);
        return auth;
    }
    
    @Override
    public void deleteAuthorization(Long id) {
        dataAuthorizationMapper.deleteById(id);
    }
    
    @Override
    public Object getAuthorizationById(Long id) {
        return dataAuthorizationMapper.selectById(id);
    }
    
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (!StringUtils.hasText(dateTimeStr)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
}

