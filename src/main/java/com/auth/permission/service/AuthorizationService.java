package com.auth.permission.service;

import com.auth.permission.dto.AuthorizationDTO;
import com.auth.permission.dto.AuthorizationQueryDTO;
import com.auth.permission.entity.DataAuthorization;
import com.auth.permission.entity.Resource;
import com.auth.permission.entity.ResourceAuthorization;
import com.auth.permission.mapper.DataAuthorizationMapper;
import com.auth.permission.mapper.ResourceAuthorizationMapper;
import com.auth.permission.mapper.ResourceMapper;
import com.auth.permission.strategy.AuthorizationStrategy;
import com.auth.permission.strategy.AuthorizationStrategyFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.auth.permission.common.Constants;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthorizationService {
    
    @Autowired
    private ResourceAuthorizationMapper resourceAuthorizationMapper;
    
    @Autowired
    private DataAuthorizationMapper dataAuthorizationMapper;
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private AuthorizationStrategyFactory strategyFactory;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 分页查询授权列表
     */
    public Map<String, Object> getAuthorizationList(AuthorizationQueryDTO query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        query.setOffset(offset);
        
        List<Map<String, Object>> resultList = new ArrayList<>();
        int total = 0;
        
        if (query.getAuthType() == null || "ACCESS".equals(query.getAuthType())) {
            // 查询使用权限授权
            List<ResourceAuthorization> accessAuths = resourceAuthorizationMapper.selectList(query);
            int accessCount = resourceAuthorizationMapper.countList(query);
            
            for (ResourceAuthorization auth : accessAuths) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", auth.getId());
                item.put("authType", "ACCESS");
                item.put("resourceId", auth.getResourceId());
                item.put("subjectType", auth.getSubjectType());
                item.put("subjectId", auth.getSubjectId());
                item.put("permissionType", auth.getPermissionType());
                item.put("action", auth.getAction());
                item.put("effectiveTime", formatDateTime(auth.getEffectiveTime()));
                item.put("expireTime", formatDateTime(auth.getExpireTime()));
                item.put("createTime", formatDateTime(auth.getCreateTime()));
                
                // 获取资源信息
                Resource resource = resourceMapper.selectById(auth.getResourceId());
                if (resource != null) {
                    item.put("resourceName", resource.getResourceName());
                    item.put("resourceType", resource.getResourceType());
                }
                
                resultList.add(item);
            }
            
            total += accessCount;
        }
        
        if (query.getAuthType() == null || "DATA".equals(query.getAuthType())) {
            // 查询数据权限授权
            List<DataAuthorization> dataAuths = dataAuthorizationMapper.selectList(query);
            int dataCount = dataAuthorizationMapper.countList(query);
            
            for (DataAuthorization auth : dataAuths) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", auth.getId());
                item.put("authType", "DATA");
                item.put("resourceId", auth.getResourceId());
                item.put("subjectType", auth.getSubjectType());
                item.put("subjectId", auth.getSubjectId());
                item.put("dataScopeType", auth.getDataScopeType());
                item.put("dataScopeValue", auth.getDataScopeValue());
                item.put("effectiveTime", formatDateTime(auth.getEffectiveTime()));
                item.put("expireTime", formatDateTime(auth.getExpireTime()));
                item.put("createTime", formatDateTime(auth.getCreateTime()));
                
                // 获取资源信息
                Resource resource = resourceMapper.selectById(auth.getResourceId());
                if (resource != null) {
                    item.put("resourceName", resource.getResourceName());
                    item.put("resourceType", resource.getResourceType());
                }
                
                resultList.add(item);
            }
            
            total += dataCount;
        }
        
        // 如果查询所有类型，需要合并排序和重新分页
        if (query.getAuthType() == null && resultList.size() > query.getPageSize()) {
            // 按创建时间倒序排序
            resultList.sort((a, b) -> {
                String timeA = (String) a.get("createTime");
                String timeB = (String) b.get("createTime");
                if (timeA == null && timeB == null) return 0;
                if (timeA == null) return 1;
                if (timeB == null) return -1;
                return timeB.compareTo(timeA);
            });
            
            // 重新分页
            int start = query.getOffset();
            int end = Math.min(start + query.getPageSize(), resultList.size());
            resultList = resultList.subList(start, end);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", resultList);
        result.put("total", total);
        result.put("pageNum", query.getPageNum());
        result.put("pageSize", query.getPageSize());
        
        return result;
    }
    
    /**
     * 创建授权
     * 使用策略模式处理不同类型的授权创建
     */
    @Transactional
    @CacheEvict(value = "permission", allEntries = true)
    public void createAuthorization(AuthorizationDTO dto) {
        AuthorizationStrategy strategy = strategyFactory.getStrategy(dto.getAuthType());
        strategy.createAuthorization(dto);
    }
    
    /**
     * 更新授权
     * 使用策略模式处理不同类型的授权更新
     */
    @Transactional
    @CacheEvict(value = "permission", allEntries = true)
    public void updateAuthorization(AuthorizationDTO dto) {
        AuthorizationStrategy strategy = strategyFactory.getStrategy(dto.getAuthType());
        strategy.updateAuthorization(dto);
    }
    
    /**
     * 删除授权
     * 使用策略模式处理不同类型的授权删除
     */
    @Transactional
    @CacheEvict(value = "permission", allEntries = true)
    public void deleteAuthorization(String authType, Long id) {
        AuthorizationStrategy strategy = strategyFactory.getStrategy(authType);
        strategy.deleteAuthorization(id);
    }
    
    /**
     * 获取授权详情
     * 使用策略模式处理不同类型的授权查询
     */
    public Map<String, Object> getAuthorization(String authType, Long id) {
        AuthorizationStrategy strategy = strategyFactory.getStrategy(authType);
        Object auth = strategy.getAuthorizationById(id);
        
        Map<String, Object> result = new HashMap<>();
        
        if (auth == null) {
            return result;
        }
        
        if (auth instanceof ResourceAuthorization) {
            ResourceAuthorization accessAuth = (ResourceAuthorization) auth;
            result.put("id", accessAuth.getId());
            result.put("authType", Constants.AUTH_TYPE_ACCESS);
            result.put("resourceId", accessAuth.getResourceId());
            result.put("subjectType", accessAuth.getSubjectType());
            result.put("subjectId", accessAuth.getSubjectId());
            result.put("permissionType", accessAuth.getPermissionType());
            result.put("action", accessAuth.getAction());
            result.put("effectiveTime", formatDateTime(accessAuth.getEffectiveTime()));
            result.put("expireTime", formatDateTime(accessAuth.getExpireTime()));
        } else if (auth instanceof DataAuthorization) {
            DataAuthorization dataAuth = (DataAuthorization) auth;
            result.put("id", dataAuth.getId());
            result.put("authType", Constants.AUTH_TYPE_DATA);
            result.put("resourceId", dataAuth.getResourceId());
            result.put("subjectType", dataAuth.getSubjectType());
            result.put("subjectId", dataAuth.getSubjectId());
            result.put("dataScopeType", dataAuth.getDataScopeType());
            result.put("dataScopeValue", dataAuth.getDataScopeValue());
            result.put("effectiveTime", formatDateTime(dataAuth.getEffectiveTime()));
            result.put("expireTime", formatDateTime(dataAuth.getExpireTime()));
        }
        
        return result;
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
    
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }
}

