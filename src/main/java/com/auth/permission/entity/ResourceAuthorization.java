package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResourceAuthorization {
    private Long id;
    private Long resourceId;
    private String subjectType; // USER, ORG, GROUP
    private Long subjectId;
    private String permissionType; // ALLOW, DENY
    private String action; // USE, VISIBILITY
    private LocalDateTime effectiveTime;
    private LocalDateTime expireTime;
    private Long creatorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

