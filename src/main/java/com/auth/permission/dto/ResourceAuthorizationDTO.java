package com.auth.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class ResourceAuthorizationDTO {
    private Long resourceId;
    private String resourceKey;
    private String resourceName;
    private String resourceType;
    private PolicyInfo policy;
    
    // 使用权限授权列表
    private List<AuthorizationItem> accessAuthorizations;
    
    // 数据权限授权列表（仅API接口）
    private List<DataAuthorizationItem> dataAuthorizations;
    
    @Data
    public static class PolicyInfo {
        private Long id;
        private String policyCode;
        private String policyName;
        private Boolean supportAccess;
        private Boolean supportVisibility;
        private Boolean supportDataFilter;
    }
    
    @Data
    public static class AuthorizationItem {
        private Long id;
        private String subjectType; // USER, ORG, GROUP
        private Long subjectId;
        private String subjectName;
        private String permissionType; // ALLOW, DENY
        private String action; // USE, VISIBILITY
        private String effectiveTime;
        private String expireTime;
    }
    
    @Data
    public static class DataAuthorizationItem {
        private Long id;
        private String subjectType; // USER, ORG, GROUP
        private Long subjectId;
        private String subjectName;
        private String dataScopeType; // DEPT, USER, GROUP
        private String dataScopeValue;
        private String effectiveTime;
        private String expireTime;
    }
}

