package com.auth.permission.dto;

import lombok.Data;

@Data
public class ResourceQueryDTO {
    private String keyword; // 资源名称/描述搜索
    private String resourceType; // 资源类型过滤
    private String policyCode; // 权限策略过滤
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Integer offset; // 用于分页计算
}

