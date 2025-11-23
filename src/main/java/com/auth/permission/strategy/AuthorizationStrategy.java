package com.auth.permission.strategy;

import com.auth.permission.dto.AuthorizationDTO;
import com.auth.permission.entity.DataAuthorization;
import com.auth.permission.entity.ResourceAuthorization;

/**
 * 授权策略接口
 * 使用策略模式处理不同类型的授权创建和更新
 */
public interface AuthorizationStrategy {
    
    /**
     * 获取策略支持的授权类型
     * @return 授权类型：ACCESS 或 DATA
     */
    String getAuthType();
    
    /**
     * 创建授权
     * @param dto 授权DTO
     * @return 创建的授权实体
     */
    Object createAuthorization(AuthorizationDTO dto);
    
    /**
     * 更新授权
     * @param dto 授权DTO
     * @return 更新后的授权实体
     */
    Object updateAuthorization(AuthorizationDTO dto);
    
    /**
     * 删除授权
     * @param id 授权ID
     */
    void deleteAuthorization(Long id);
    
    /**
     * 根据ID查询授权
     * @param id 授权ID
     * @return 授权实体
     */
    Object getAuthorizationById(Long id);
}

