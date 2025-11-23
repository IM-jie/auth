package com.auth.permission.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class AuthorizationDTO {
    private Long id;
    
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;
    
    @NotBlank(message = "授权对象类型不能为空")
    private String subjectType; // USER, ORG, GROUP
    
    @NotNull(message = "授权对象ID不能为空")
    private Long subjectId;
    
    private String permissionType; // ALLOW, DENY（使用权限授权需要）
    private String action; // USE, VISIBILITY（使用权限授权需要）
    
    private String dataScopeType; // DEPT, USER, GROUP（数据权限授权需要）
    private String dataScopeValue; // JSON格式（数据权限授权需要）
    
    private String effectiveTime; // 生效时间
    private String expireTime; // 失效时间
    
    private String authType; // ACCESS, DATA - 授权类型
    
    private Long operatorId; // 操作人ID
}

