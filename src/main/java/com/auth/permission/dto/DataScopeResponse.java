package com.auth.permission.dto;

import lombok.Data;
import java.util.List;

@Data
public class DataScopeResponse {
    private List<Long> userIds;
    private List<Long> deptIds;
    private List<Long> groupIds;
    private String scopeJson; // 完整的权限范围JSON
}

