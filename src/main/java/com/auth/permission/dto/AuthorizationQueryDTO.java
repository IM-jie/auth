package com.auth.permission.dto;

import lombok.Data;

@Data
public class AuthorizationQueryDTO {
    private Long resourceId; // 资源ID（可选）
    private String resourceType; // 资源类型（可选）
    private String subjectType; // 授权对象类型（可选）
    private Long subjectId; // 授权对象ID（可选）
    private String permissionType; // 权限类型：ALLOW, DENY（可选）
    private String action; // 操作类型：USE, VISIBILITY（可选）
    private String authType; // 授权类型：ACCESS, DATA（可选）
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Integer offset; // 用于分页计算
}

