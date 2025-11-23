package com.auth.permission.service;

import com.auth.permission.mapper.OrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrganizationService {
    
    @Autowired
    private OrganizationMapper organizationMapper;
    
    /**
     * 获取组织及其所有子组织的ID列表（包含层级）
     */
    @Cacheable(value = "orgChildren", key = "#orgId")
    public List<Long> getOrgAndChildrenIds(Long orgId) {
        Set<Long> orgIds = new HashSet<>();
        orgIds.add(orgId);
        
        // 递归获取所有子组织
        List<Long> childrenIds = organizationMapper.selectChildrenIds(orgId);
        for (Long childId : childrenIds) {
            orgIds.addAll(getOrgAndChildrenIds(childId));
        }
        
        return new ArrayList<>(orgIds);
    }
    
    /**
     * 根据组织路径获取该组织及其所有子组织的ID列表
     */
    public List<Long> getOrgAndChildrenIdsByPath(String orgPath) {
        List<Long> allIds = organizationMapper.selectAllChildrenIdsByPath(orgPath);
        return allIds;
    }
}

