package com.auth.permission.controller;

import com.auth.permission.common.Result;
import com.auth.permission.dto.AuthorizationDTO;
import com.auth.permission.dto.AuthorizationQueryDTO;
import com.auth.permission.service.AuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 授权管理接口
 */
@RestController
@RequestMapping("/api/authorization")
@Validated
public class AuthorizationController {
    
    @Autowired
    private AuthorizationService authorizationService;
    
    /**
     * 获取授权列表
     * GET /api/authorization/list
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getAuthorizationList(@Valid AuthorizationQueryDTO query) {
        Map<String, Object> result = authorizationService.getAuthorizationList(query);
        return Result.success(result);
    }
    
    /**
     * 获取授权详情
     * GET /api/authorization/{authType}/{id}
     */
    @GetMapping("/{authType}/{id}")
    public Result<Map<String, Object>> getAuthorization(
            @PathVariable String authType,
            @PathVariable Long id) {
        Map<String, Object> result = authorizationService.getAuthorization(authType, id);
        if (result.isEmpty()) {
            return Result.error("授权记录不存在");
        }
        return Result.success(result);
    }
    
    /**
     * 创建授权
     * POST /api/authorization
     */
    @PostMapping
    public Result<Void> createAuthorization(@Valid @RequestBody AuthorizationDTO dto) {
        authorizationService.createAuthorization(dto);
        return Result.success("授权创建成功", null);
    }
    
    /**
     * 更新授权
     * PUT /api/authorization/{authType}/{id}
     */
    @PutMapping("/{authType}/{id}")
    public Result<Void> updateAuthorization(
            @PathVariable String authType,
            @PathVariable Long id,
            @Valid @RequestBody AuthorizationDTO dto) {
        dto.setId(id);
        dto.setAuthType(authType);
        authorizationService.updateAuthorization(dto);
        return Result.success("授权更新成功", null);
    }
    
    /**
     * 删除授权
     * DELETE /api/authorization/{authType}/{id}
     */
    @DeleteMapping("/{authType}/{id}")
    public Result<Void> deleteAuthorization(
            @PathVariable String authType,
            @PathVariable Long id) {
        authorizationService.deleteAuthorization(authType, id);
        return Result.success("授权删除成功", null);
    }
}

