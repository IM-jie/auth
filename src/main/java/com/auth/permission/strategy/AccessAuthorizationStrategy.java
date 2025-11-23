package com.auth.permission.strategy;

import com.auth.permission.common.Constants;
import com.auth.permission.dto.AuthorizationDTO;
import com.auth.permission.entity.ResourceAuthorization;
import com.auth.permission.mapper.ResourceAuthorizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 使用权限授权策略
 * 处理使用权限（Allow/Deny）的创建、更新、删除
 */
@Component
public class AccessAuthorizationStrategy implements AuthorizationStrategy {
    
    @Autowired
    private ResourceAuthorizationMapper resourceAuthorizationMapper;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public String getAuthType() {
        return Constants.AUTH_TYPE_ACCESS;
    }
    
    @Override
    public Object createAuthorization(AuthorizationDTO dto) {
        ResourceAuthorization auth = new ResourceAuthorization();
        auth.setResourceId(dto.getResourceId());
        auth.setSubjectType(dto.getSubjectType());
        auth.setSubjectId(dto.getSubjectId());
        auth.setPermissionType(dto.getPermissionType());
        auth.setAction(dto.getAction());
        auth.setEffectiveTime(parseDateTime(dto.getEffectiveTime()));
        auth.setExpireTime(parseDateTime(dto.getExpireTime()));
        auth.setCreatorId(dto.getOperatorId());
        
        resourceAuthorizationMapper.insert(auth);
        return auth;
    }
    
    @Override
    public Object updateAuthorization(AuthorizationDTO dto) {
        ResourceAuthorization auth = resourceAuthorizationMapper.selectById(dto.getId());
        if (auth == null) {
            throw new RuntimeException("授权记录不存在");
        }
        
        auth.setResourceId(dto.getResourceId());
        auth.setSubjectType(dto.getSubjectType());
        auth.setSubjectId(dto.getSubjectId());
        auth.setPermissionType(dto.getPermissionType());
        auth.setAction(dto.getAction());
        auth.setEffectiveTime(parseDateTime(dto.getEffectiveTime()));
        auth.setExpireTime(parseDateTime(dto.getExpireTime()));
        
        resourceAuthorizationMapper.update(auth);
        return auth;
    }
    
    @Override
    public void deleteAuthorization(Long id) {
        resourceAuthorizationMapper.deleteById(id);
    }
    
    @Override
    public Object getAuthorizationById(Long id) {
        return resourceAuthorizationMapper.selectById(id);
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

