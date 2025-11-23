package com.auth.permission.service;

import com.auth.permission.dto.ResourceAuthorizationDTO;
import com.auth.permission.dto.ResourceDTO;
import com.auth.permission.dto.ResourceQueryDTO;
import com.auth.permission.dto.SaveAuthorizationRequest;
import com.auth.permission.entity.DataAuthorization;
import com.auth.permission.entity.Resource;
import com.auth.permission.entity.ResourceAuthorization;
import com.auth.permission.mapper.DataAuthorizationMapper;
import com.auth.permission.mapper.ResourceAuthorizationMapper;
import com.auth.permission.mapper.ResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResourceService {
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private ResourceAuthorizationMapper resourceAuthorizationMapper;
    
    @Autowired
    private DataAuthorizationMapper dataAuthorizationMapper;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 分页查询资源列表
     */
    public Map<String, Object> getResourceList(ResourceQueryDTO query) {
        // 计算offset
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        query.setOffset(offset);
        
        List<Resource> resources = resourceMapper.selectList(query);
        int total = resourceMapper.countList(query);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", resources);
        result.put("total", total);
        result.put("pageNum", query.getPageNum());
        result.put("pageSize", query.getPageSize());
        
        return result;
    }
    
    /**
     * 获取资源授权详情
     */
    public ResourceAuthorizationDTO getResourceAuthorization(Long resourceId) {
        Resource resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            return null;
        }
        
        ResourceAuthorizationDTO dto = new ResourceAuthorizationDTO();
        dto.setResourceId(resource.getId());
        dto.setResourceKey(resource.getResourceKey());
        dto.setResourceName(resource.getResourceName());
        dto.setResourceType(resource.getResourceType());
        
        // 设置策略信息
        if (resource.getPolicy() != null) {
            ResourceAuthorizationDTO.PolicyInfo policyInfo = new ResourceAuthorizationDTO.PolicyInfo();
            policyInfo.setId(resource.getPolicy().getId());
            policyInfo.setPolicyCode(resource.getPolicy().getPolicyCode());
            policyInfo.setPolicyName(resource.getPolicy().getPolicyName());
            policyInfo.setSupportAccess(resource.getPolicy().getSupportAccess() == 1);
            policyInfo.setSupportVisibility(resource.getPolicy().getSupportVisibility() == 1);
            policyInfo.setSupportDataFilter(resource.getPolicy().getSupportDataFilter() == 1);
            dto.setPolicy(policyInfo);
        }
        
        // 查询使用权限授权列表
        List<ResourceAuthorization> accessAuths = resourceAuthorizationMapper.selectEffectiveByResourceAndAction(
            resourceId, "USE"
        );
        List<ResourceAuthorization> visibilityAuths = resourceAuthorizationMapper.selectEffectiveByResourceAndAction(
            resourceId, "VISIBILITY"
        );
        
        List<ResourceAuthorizationDTO.AuthorizationItem> accessItems = new ArrayList<>();
        for (ResourceAuthorization auth : accessAuths) {
            ResourceAuthorizationDTO.AuthorizationItem item = convertToAuthItem(auth);
            accessItems.add(item);
        }
        dto.setAccessAuthorizations(accessItems);
        
        // 如果策略支持数据权限，查询数据权限授权列表
        if (resource.getPolicy() != null && resource.getPolicy().getSupportDataFilter() == 1) {
            List<DataAuthorization> dataAuths = dataAuthorizationMapper.selectEffectiveByResource(resourceId);
            List<ResourceAuthorizationDTO.DataAuthorizationItem> dataItems = new ArrayList<>();
            for (DataAuthorization auth : dataAuths) {
                ResourceAuthorizationDTO.DataAuthorizationItem item = convertToDataAuthItem(auth);
                dataItems.add(item);
            }
            dto.setDataAuthorizations(dataItems);
        }
        
        return dto;
    }
    
    /**
     * 保存资源授权
     */
    @Transactional
    @CacheEvict(value = "permission", allEntries = true)
    public void saveAuthorization(SaveAuthorizationRequest request) {
        Long resourceId = request.getResourceId();
        
        // 1. 删除原有授权记录
        resourceAuthorizationMapper.deleteByResourceId(resourceId);
        dataAuthorizationMapper.deleteByResourceId(resourceId);
        
        // 2. 保存使用权限授权
        if (request.getAccessAuthorizations() != null) {
            for (SaveAuthorizationRequest.AccessAuthItem item : request.getAccessAuthorizations()) {
                ResourceAuthorization auth = new ResourceAuthorization();
                auth.setResourceId(resourceId);
                auth.setSubjectType(item.getSubjectType());
                auth.setSubjectId(item.getSubjectId());
                auth.setPermissionType(item.getPermissionType());
                auth.setAction(item.getAction());
                auth.setEffectiveTime(parseDateTime(item.getEffectiveTime()));
                auth.setExpireTime(parseDateTime(item.getExpireTime()));
                auth.setCreatorId(request.getOperatorId());
                resourceAuthorizationMapper.insert(auth);
            }
        }
        
        // 3. 保存数据权限授权
        if (request.getDataAuthorizations() != null) {
            for (SaveAuthorizationRequest.DataAuthItem item : request.getDataAuthorizations()) {
                DataAuthorization auth = new DataAuthorization();
                auth.setResourceId(resourceId);
                auth.setSubjectType(item.getSubjectType());
                auth.setSubjectId(item.getSubjectId());
                auth.setDataScopeType(item.getDataScopeType());
                auth.setDataScopeValue(item.getDataScopeValue());
                auth.setEffectiveTime(parseDateTime(item.getEffectiveTime()));
                auth.setExpireTime(parseDateTime(item.getExpireTime()));
                auth.setCreatorId(request.getOperatorId());
                dataAuthorizationMapper.insert(auth);
            }
        }
    }
    
    private ResourceAuthorizationDTO.AuthorizationItem convertToAuthItem(ResourceAuthorization auth) {
        ResourceAuthorizationDTO.AuthorizationItem item = new ResourceAuthorizationDTO.AuthorizationItem();
        item.setId(auth.getId());
        item.setSubjectType(auth.getSubjectType());
        item.setSubjectId(auth.getSubjectId());
        item.setPermissionType(auth.getPermissionType());
        item.setAction(auth.getAction());
        item.setEffectiveTime(formatDateTime(auth.getEffectiveTime()));
        item.setExpireTime(formatDateTime(auth.getExpireTime()));
        // TODO: 设置subjectName（需要查询用户/组织/用户组名称）
        return item;
    }
    
    private ResourceAuthorizationDTO.DataAuthorizationItem convertToDataAuthItem(DataAuthorization auth) {
        ResourceAuthorizationDTO.DataAuthorizationItem item = new ResourceAuthorizationDTO.DataAuthorizationItem();
        item.setId(auth.getId());
        item.setSubjectType(auth.getSubjectType());
        item.setSubjectId(auth.getSubjectId());
        item.setDataScopeType(auth.getDataScopeType());
        item.setDataScopeValue(auth.getDataScopeValue());
        item.setEffectiveTime(formatDateTime(auth.getEffectiveTime()));
        item.setExpireTime(formatDateTime(auth.getExpireTime()));
        // TODO: 设置subjectName（需要查询用户/组织/用户组名称）
        return item;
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
    
    /**
     * 创建资源
     */
    @Transactional
    public Resource createResource(ResourceDTO dto) {
        // 检查资源标识是否已存在
        Resource existing = resourceMapper.selectByKey(dto.getResourceKey());
        if (existing != null) {
            throw new RuntimeException("资源标识已存在：" + dto.getResourceKey());
        }
        
        Resource resource = new Resource();
        resource.setResourceKey(dto.getResourceKey());
        resource.setResourceName(dto.getResourceName());
        resource.setResourceType(dto.getResourceType());
        resource.setPolicyId(dto.getPolicyId());
        resource.setDescription(dto.getDescription());
        resource.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        
        resourceMapper.insert(resource);
        return resourceMapper.selectById(resource.getId());
    }
    
    /**
     * 更新资源
     */
    @Transactional
    public Resource updateResource(ResourceDTO dto) {
        Resource existing = resourceMapper.selectById(dto.getId());
        if (existing == null) {
            throw new RuntimeException("资源不存在");
        }
        
        // 如果修改了资源标识，检查新标识是否已存在
        if (!existing.getResourceKey().equals(dto.getResourceKey())) {
            Resource keyExists = resourceMapper.selectByKey(dto.getResourceKey());
            if (keyExists != null) {
                throw new RuntimeException("资源标识已存在：" + dto.getResourceKey());
            }
        }
        
        Resource resource = new Resource();
        resource.setId(dto.getId());
        resource.setResourceKey(dto.getResourceKey());
        resource.setResourceName(dto.getResourceName());
        resource.setResourceType(dto.getResourceType());
        resource.setPolicyId(dto.getPolicyId());
        resource.setDescription(dto.getDescription());
        resource.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        
        resourceMapper.update(resource);
        return resourceMapper.selectById(resource.getId());
    }
    
    /**
     * 删除资源（软删除）
     */
    @Transactional
    public void deleteResource(Long resourceId) {
        Resource existing = resourceMapper.selectById(resourceId);
        if (existing == null) {
            throw new RuntimeException("资源不存在");
        }
        resourceMapper.deleteById(resourceId);
    }
    
    /**
     * 获取资源详情
     */
    public Resource getResource(Long id) {
        return resourceMapper.selectById(id);
    }
}

