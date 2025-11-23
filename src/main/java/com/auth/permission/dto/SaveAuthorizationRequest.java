package com.auth.permission.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class SaveAuthorizationRequest {
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;
    
    // 资源权限授权列表
    private List<AccessAuthItem> accessAuthorizations;
    
    // 数据权限授权列表
    private List<DataAuthItem> dataAuthorizations;
    
    private Long operatorId; // 操作人ID
    
    @Data
    public static class AccessAuthItem {
        private String subjectType; // USER, ORG, GROUP
        private Long subjectId;
        private String permissionType; // ALLOW, DENY
        private String action; // USE, VISIBILITY
        private String effectiveTime;
        private String expireTime;
    }
    
    @Data
    public static class DataAuthItem {
        private String subjectType; // USER, ORG, GROUP
        private Long subjectId;
        private String dataScopeType; // DEPT, USER, GROUP
        private String dataScopeValue; // JSON格式或ID列表
        private String effectiveTime;
        private String expireTime;
    }
}

