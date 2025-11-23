package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Policy {
    private Long id;
    private String policyCode;
    private String policyName;
    private String policyType;
    private String description;
    private Integer supportAccess;
    private Integer supportVisibility;
    private Integer supportDataFilter;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

