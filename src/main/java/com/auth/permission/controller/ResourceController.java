package com.auth.permission.controller;

import com.auth.permission.common.Result;
import com.auth.permission.dto.ResourceAuthorizationDTO;
import com.auth.permission.dto.ResourceDTO;
import com.auth.permission.dto.ResourceQueryDTO;
import com.auth.permission.dto.SaveAuthorizationRequest;
import com.auth.permission.entity.Policy;
import com.auth.permission.entity.Resource;
import com.auth.permission.service.PolicyService;
import com.auth.permission.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 资源管理和授权接口
 */
@RestController
@RequestMapping("/api/resource")
@Validated
public class ResourceController {
    
    @Autowired
    private ResourceService resourceService;
    
    @Autowired
    private PolicyService policyService;
    
    /**
     * 资源管理列表页 - 分页查询资源
     * GET /api/resource/list
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getResourceList(@Valid ResourceQueryDTO query) {
        Map<String, Object> result = resourceService.getResourceList(query);
        return Result.success(result);
    }
    
    /**
     * 资源授权详情页 - 获取资源授权信息
     * GET /api/resource/{resourceId}/authorization
     */
    @GetMapping("/{resourceId}/authorization")
    public Result<ResourceAuthorizationDTO> getResourceAuthorization(@PathVariable Long resourceId) {
        ResourceAuthorizationDTO dto = resourceService.getResourceAuthorization(resourceId);
        if (dto == null) {
            return Result.error("资源不存在");
        }
        return Result.success(dto);
    }
    
    /**
     * 资源授权详情页 - 保存资源授权
     * POST /api/resource/authorization
     */
    @PostMapping("/authorization")
    public Result<Void> saveAuthorization(@Valid @RequestBody SaveAuthorizationRequest request) {
        resourceService.saveAuthorization(request);
        return Result.success("授权保存成功", null);
    }
    
    /**
     * 获取所有权限策略（用于下拉选择）
     * GET /api/resource/policies
     */
    @GetMapping("/policies")
    public Result<List<Policy>> getAllPolicies() {
        List<Policy> policies = policyService.getAllPolicies();
        return Result.success(policies);
    }
    
    /**
     * 创建资源
     * POST /api/resource
     */
    @PostMapping
    public Result<Resource> createResource(@Valid @RequestBody ResourceDTO dto) {
        Resource resource = resourceService.createResource(dto);
        return Result.success("资源创建成功", resource);
    }
    
    /**
     * 更新资源
     * PUT /api/resource/{id}
     */
    @PutMapping("/{id}")
    public Result<Resource> updateResource(@PathVariable Long id, @Valid @RequestBody ResourceDTO dto) {
        dto.setId(id);
        Resource resource = resourceService.updateResource(dto);
        return Result.success("资源更新成功", resource);
    }
    
    /**
     * 删除资源（软删除）
     * DELETE /api/resource/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteResource(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return Result.success("资源删除成功", null);
    }
    
    /**
     * 获取资源详情（用于编辑）
     * GET /api/resource/{id}
     */
    @GetMapping("/{id}")
    public Result<Resource> getResource(@PathVariable Long id) {
        Resource resource = resourceService.getResource(id);
        if (resource == null) {
            return Result.error("资源不存在");
        }
        return Result.success(resource);
    }
}

