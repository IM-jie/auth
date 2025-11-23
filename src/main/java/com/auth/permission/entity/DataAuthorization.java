package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DataAuthorization {
    private Long id;
    private Long resourceId;
    private String subjectType; // USER, ORG, GROUP
    private Long subjectId;
    private String dataScopeType; // DEPT, USER, GROUP
    private String dataScopeValue; // JSON格式
    private LocalDateTime effectiveTime;
    private LocalDateTime expireTime;
    private Long creatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

