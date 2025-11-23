package com.auth.permission.service;

import com.auth.permission.common.Constants;
import com.auth.permission.dto.CheckAccessResponse;
import com.auth.permission.dto.DataScopeResponse;
import com.auth.permission.entity.DataAuthorization;
import com.auth.permission.entity.Resource;
import com.auth.permission.entity.ResourceAuthorization;
import com.auth.permission.mapper.DataAuthorizationMapper;
import com.auth.permission.mapper.ResourceAuthorizationMapper;
import com.auth.permission.mapper.ResourceMapper;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PermissionService {
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private ResourceAuthorizationMapper resourceAuthorizationMapper;
    
    @Autowired
    private DataAuthorizationMapper dataAuthorizationMapper;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OrganizationService organizationService;
    
    /**
     * 检查用户对资源的权限
     */
    @Cacheable(value = "permission", key = "#subjectId + ':' + #resourceKey + ':' + #action")
    public CheckAccessResponse checkAccess(Long subjectId, String resourceType, String resourceKey, String action) {
        CheckAccessResponse response = new CheckAccessResponse();
        response.setPermitted(false);
        
        // 1. 查询资源
        Resource resource = resourceMapper.selectByKey(resourceKey);
        if (resource == null || !resourceType.equals(resource.getResourceType())) {
            response.setMessage("资源不存在");
            return response;
        }
        
        // 2. 获取用户关联的组织和用户组
        List<Long> orgIds = userService.getUserOrgIds(subjectId);
        List<Long> groupIds = userService.getUserGroupIds(subjectId);
        
        // 3. 查询权限授权记录
        List<ResourceAuthorization> authorizations = resourceAuthorizationMapper.selectByUserAndResource(
            subjectId, orgIds, groupIds, resource.getId(), action
        );
        
        if (authorizations.isEmpty()) {
            response.setMessage("无权限");
            return response;
        }
        
        // 4. 应用Deny优先规则
        boolean hasDeny = authorizations.stream()
            .anyMatch(auth -> Constants.PERMISSION_TYPE_DENY.equals(auth.getPermissionType()));
        
        if (hasDeny) {
            response.setPermitted(false);
            response.setMessage("权限被禁用");
            return response;
        }
        
        // 5. 检查是否有Allow权限
        boolean hasAllow = authorizations.stream()
            .anyMatch(auth -> Constants.PERMISSION_TYPE_ALLOW.equals(auth.getPermissionType()));
        
        if (hasAllow) {
            response.setPermitted(true);
            response.setMessage("有权限");
        } else {
            response.setPermitted(false);
            response.setMessage("无权限");
        }
        
        return response;
    }
    
    /**
     * 获取用户拥有权限的资源列表
     */
    public List<String> getAuthorizedResourceKeys(Long subjectId, String resourceType, String action) {
        // 获取用户关联的组织和用户组
        List<Long> orgIds = userService.getUserOrgIds(subjectId);
        List<Long> groupIds = userService.getUserGroupIds(subjectId);
        
        // 查询授权的资源Key列表（已应用Deny优先规则）
        return resourceAuthorizationMapper.selectAuthorizedResourceKeys(
            subjectId, orgIds, groupIds, resourceType, action
        );
    }
    
    /**
     * 获取用户在API资源上的数据权限范围
     */
    public DataScopeResponse getDataScope(Long subjectId, String resourceKey) {
        DataScopeResponse response = new DataScopeResponse();
        response.setUserIds(new ArrayList<>());
        response.setDeptIds(new ArrayList<>());
        response.setGroupIds(new ArrayList<>());
        
        // 1. 查询资源
        Resource resource = resourceMapper.selectByKey(resourceKey);
        if (resource == null || !Constants.RESOURCE_TYPE_API.equals(resource.getResourceType())) {
            response.setScopeJson("{}");
            return response;
        }
        
        // 2. 获取用户关联的组织和用户组
        List<Long> orgIds = userService.getUserOrgIds(subjectId);
        List<Long> groupIds = userService.getUserGroupIds(subjectId);
        
        // 3. 查询数据权限授权记录
        List<DataAuthorization> dataAuths = dataAuthorizationMapper.selectByUserAndResource(
            subjectId, orgIds, groupIds, resource.getId()
        );
        
        if (dataAuths.isEmpty()) {
            response.setScopeJson("{}");
            return response;
        }
        
        // 4. 计算数据权限并集
        Set<Long> userIdSet = new HashSet<>();
        Set<Long> deptIdSet = new HashSet<>();
        Set<Long> groupIdSet = new HashSet<>();
        
        for (DataAuthorization auth : dataAuths) {
            String dataScopeType = auth.getDataScopeType();
            String dataScopeValue = auth.getDataScopeValue();
            
            if (!StringUtils.hasText(dataScopeValue)) {
                continue;
            }
            
            // 解析数据范围值
            if (Constants.DATA_SCOPE_TYPE_DEPT.equals(dataScopeType)) {
                List<Long> deptIds = parseDataScopeValue(dataScopeValue);
                deptIdSet.addAll(deptIds);
                
                // 部门层级自动包含：获取每个部门的所有子部门
                for (Long deptId : deptIds) {
                    List<Long> childrenIds = organizationService.getOrgAndChildrenIds(deptId);
                    deptIdSet.addAll(childrenIds);
                }
            } else if (Constants.DATA_SCOPE_TYPE_USER.equals(dataScopeType)) {
                List<Long> userIds = parseDataScopeValue(dataScopeValue);
                userIdSet.addAll(userIds);
            } else if (Constants.DATA_SCOPE_TYPE_GROUP.equals(dataScopeType)) {
                List<Long> groupIdsFromAuth = parseDataScopeValue(dataScopeValue);
                groupIdSet.addAll(groupIdsFromAuth);
            }
        }
        
        // 5. 构建响应
        response.setUserIds(new ArrayList<>(userIdSet));
        response.setDeptIds(new ArrayList<>(deptIdSet));
        response.setGroupIds(new ArrayList<>(groupIdSet));
        
        // 6. 构建JSON格式的数据权限范围
        Map<String, Object> scopeMap = new HashMap<>();
        scopeMap.put("user_ids", response.getUserIds());
        scopeMap.put("dept_ids", response.getDeptIds());
        scopeMap.put("group_ids", response.getGroupIds());
        response.setScopeJson(JSON.toJSONString(scopeMap));
        
        return response;
    }
    
    /**
     * 解析数据范围值（支持JSON数组或逗号分隔的字符串）
     */
    private List<Long> parseDataScopeValue(String value) {
        List<Long> result = new ArrayList<>();
        if (!StringUtils.hasText(value)) {
            return result;
        }
        
        try {
            // 尝试解析为JSON数组
            JSONArray jsonArray = JSON.parseArray(value);
            for (int i = 0; i < jsonArray.size(); i++) {
                Object item = jsonArray.get(i);
                if (item instanceof Number) {
                    result.add(((Number) item).longValue());
                }
            }
        } catch (Exception e) {
            // 如果不是JSON，尝试按逗号分隔
            String[] parts = value.split(",");
            for (String part : parts) {
                try {
                    result.add(Long.parseLong(part.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        
        return result;
    }
}

