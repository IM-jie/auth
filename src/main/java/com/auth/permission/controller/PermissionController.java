package com.auth.permission.controller;

import com.auth.permission.common.Result;
import com.auth.permission.dto.CheckAccessRequest;
import com.auth.permission.dto.CheckAccessResponse;
import com.auth.permission.dto.DataScopeResponse;
import com.auth.permission.dto.GetAuthorizedListRequest;
import com.auth.permission.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 权限服务核心接口
 */
@RestController
@RequestMapping("/api/permission")
@Validated
public class PermissionController {
    
    @Autowired
    private PermissionService permissionService;
    
    /**
     * 接口一：权限判断 (Check Access)
     * POST /api/permission/checkAccess
     */
    @PostMapping("/checkAccess")
    public Result<CheckAccessResponse> checkAccess(@Valid @RequestBody CheckAccessRequest request) {
        CheckAccessResponse response = permissionService.checkAccess(
            request.getSubjectId(),
            request.getResourceType(),
            request.getResourceKey(),
            request.getAction()
        );
        return Result.success(response);
    }
    
    /**
     * 接口二：权限列表获取 (Get Authorized List)
     * GET /api/permission/getAuthorizedList
     */
    @GetMapping("/getAuthorizedList")
    public Result<List<String>> getAuthorizedList(@Valid GetAuthorizedListRequest request) {
        List<String> resourceKeys = permissionService.getAuthorizedResourceKeys(
            request.getSubjectId(),
            request.getResourceType(),
            request.getAction()
        );
        return Result.success(resourceKeys);
    }
    
    /**
     * 接口三：数据权限过滤（Get Data Scope - 针对 API 资源）
     * GET /api/permission/getDataScope
     */
    @GetMapping("/getDataScope")
    public Result<DataScopeResponse> getDataScope(
            @RequestParam Long subjectId,
            @RequestParam String resourceKey) {
        DataScopeResponse response = permissionService.getDataScope(subjectId, resourceKey);
        return Result.success(response);
    }
}

