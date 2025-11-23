package com.auth.permission.common;

public class Constants {
    // 授权对象类型
    public static final String SUBJECT_TYPE_USER = "USER";
    public static final String SUBJECT_TYPE_ORG = "ORG";
    public static final String SUBJECT_TYPE_GROUP = "GROUP";
    
    // 权限类型
    public static final String PERMISSION_TYPE_ALLOW = "ALLOW";
    public static final String PERMISSION_TYPE_DENY = "DENY";
    
    // 操作类型
    public static final String ACTION_USE = "USE";
    public static final String ACTION_VISIBILITY = "VISIBILITY";
    
    // 资源类型
    public static final String RESOURCE_TYPE_DATASOURCE = "DATASOURCE";
    public static final String RESOURCE_TYPE_API = "API";
    public static final String RESOURCE_TYPE_REPORT = "REPORT";
    public static final String RESOURCE_TYPE_MENU = "MENU";
    
    // 策略类型
    public static final String POLICY_TYPE_API = "API_POLICY";
    public static final String POLICY_TYPE_DATASOURCE = "DATASOURCE_POLICY";
    public static final String POLICY_TYPE_VISIBILITY = "VISIBILITY_POLICY";
    
    // 数据范围类型
    public static final String DATA_SCOPE_TYPE_DEPT = "DEPT";
    public static final String DATA_SCOPE_TYPE_USER = "USER";
    public static final String DATA_SCOPE_TYPE_GROUP = "GROUP";
    
    // 授权类型
    public static final String AUTH_TYPE_ACCESS = "ACCESS";
    public static final String AUTH_TYPE_DATA = "DATA";
    
    // 缓存Key前缀
    public static final String CACHE_KEY_PERMISSION = "permission:";
    public static final String CACHE_KEY_USER_ORGS = "user:orgs:";
    public static final String CACHE_KEY_USER_GROUPS = "user:groups:";
    public static final String CACHE_KEY_ORG_CHILDREN = "org:children:";
}

