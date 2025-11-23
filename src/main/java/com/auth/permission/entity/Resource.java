package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Resource {
    private Long id;
    private String resourceKey;
    private String resourceName;
    private String resourceType;
    private Long policyId;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联对象
    private Policy policy;
}

