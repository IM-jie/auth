# 统一权限管理系统

基于Spring Boot + MyBatis + MySQL实现的统一权限管理系统，支持多种资源类型的权限控制和数据权限管理。

## 功能特性

- ✅ 统一权限管理：支持数据源、API接口、BI报表、菜单等多种资源类型
- ✅ 灵活授权方式：支持用户、组织（部门）、用户组三种授权对象
- ✅ 权限策略体系：可扩展的权限策略设计，支持策略复用
- ✅ 双重权限控制：使用权限（Allow/Deny）和数据权限（Data Filter）
- ✅ Deny优先规则：禁用权限优先于允许权限
- ✅ 部门层级授权：支持无限级部门层级，自动包含下级部门权限
- ✅ 数据权限叠加：数据权限支持并集计算
- ✅ 高性能缓存：Redis缓存优化权限判断性能
- ✅ RESTful API：标准化的权限服务接口

## 技术栈

- Spring Boot 2.7.14
- MyBatis 2.3.1
- MySQL 8.0
- Redis（缓存）
- Druid（连接池）
- Lombok

## 项目结构

```
src/main/java/com/auth/permission/
├── PermissionServiceApplication.java    # 启动类
├── common/                              # 通用类
│   ├── Constants.java                   # 常量定义
│   └── Result.java                      # 统一响应结果
├── config/                              # 配置类
│   ├── CorsConfig.java                  # 跨域配置
│   ├── GlobalExceptionHandler.java      # 全局异常处理
│   └── RedisConfig.java                 # Redis缓存配置
├── controller/                          # 控制器层
│   ├── PermissionController.java        # 权限服务核心接口
│   └── ResourceController.java          # 资源管理接口
├── dto/                                 # 数据传输对象
│   ├── CheckAccessRequest.java
│   ├── CheckAccessResponse.java
│   ├── DataScopeResponse.java
│   ├── GetAuthorizedListRequest.java
│   ├── ResourceAuthorizationDTO.java
│   ├── ResourceQueryDTO.java
│   └── SaveAuthorizationRequest.java
├── entity/                              # 实体类
│   ├── DataAuthorization.java
│   ├── Group.java
│   ├── Organization.java
│   ├── Policy.java
│   ├── Resource.java
│   ├── ResourceAuthorization.java
│   └── User.java
├── mapper/                              # MyBatis Mapper接口
│   ├── DataAuthorizationMapper.java
│   ├── OrganizationMapper.java
│   ├── ResourceAuthorizationMapper.java
│   ├── ResourceMapper.java
│   └── UserMapper.java
└── service/                              # 服务层
    ├── OrganizationService.java
    ├── PermissionService.java           # 核心权限服务
    ├── ResourceService.java             # 资源管理服务
    └── UserService.java
```

## 数据库设计

### 核心表结构

1. **sys_user** - 用户表
2. **sys_organization** - 组织（部门）表
3. **sys_group** - 用户组表
4. **sys_resource** - 资源表
5. **sys_policy** - 权限策略表
6. **sys_resource_authorization** - 资源权限授权表（Allow/Deny）
7. **sys_data_authorization** - 数据权限授权表（仅API接口）
8. **sys_user_organization** - 用户-组织关联表
9. **sys_user_group** - 用户-用户组关联表
10. **sys_operation_log** - 操作日志表

详细表结构请查看 `src/main/resources/db/schema.sql`

## 核心API接口

### 1. 权限判断接口
```
POST /api/permission/checkAccess
请求体：
{
  "subjectId": 1,
  "resourceType": "API",
  "resourceKey": "api_user_list",
  "action": "USE"
}
响应：
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "permitted": true,
    "message": "有权限"
  }
}
```

### 2. 权限列表获取接口
```
GET /api/permission/getAuthorizedList?subjectId=1&resourceType=REPORT&action=VISIBILITY
响应：
{
  "code": 200,
  "message": "操作成功",
  "data": ["report_001", "report_002"]
}
```

### 3. 数据权限范围接口
```
GET /api/permission/getDataScope?subjectId=1&resourceKey=api_user_list
响应：
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userIds": [1, 2, 3],
    "deptIds": [10, 11, 12],
    "groupIds": [20, 21],
    "scopeJson": "{\"user_ids\":[1,2,3],\"dept_ids\":[10,11,12],\"group_ids\":[20,21]}"
  }
}
```

### 4. 资源列表查询接口
```
GET /api/resource/list?keyword=用户&resourceType=API&pageNum=1&pageSize=10
```

### 5. 资源授权详情接口
```
GET /api/resource/{resourceId}/authorization
```

### 6. 保存资源授权接口
```
POST /api/resource/authorization
请求体：
{
  "resourceId": 1,
  "accessAuthorizations": [
    {
      "subjectType": "USER",
      "subjectId": 1,
      "permissionType": "ALLOW",
      "action": "USE"
    }
  ],
  "dataAuthorizations": [
    {
      "subjectType": "ORG",
      "subjectId": 10,
      "dataScopeType": "DEPT",
      "dataScopeValue": "[10, 11, 12]"
    }
  ],
  "operatorId": 1
}
```

## 权限策略说明

### API接口策略
- 支持使用权限（Access）
- 支持数据权限（Data Filter）
- 授权对象：User/Org/Group

### 数据源策略
- 仅支持使用权限（Use）
- 授权对象：User/Org/Group

### 可见性策略
- 仅支持可见权限（Visibility）
- 适用于报表和菜单
- 授权对象：User/Org/Group

## 权限生效规则

### 使用/可见权限
1. **Allow规则**：用户拥有任意一种方式（User/Dept/Group）的允许授权，即可使用/查看资源
2. **Deny优先规则**：用户被禁用授权，则无论之前是否允许，最终都以禁用为准

### 数据权限（API接口）
1. **并集计算**：数据权限按所有授权对象（用户、部门、用户组）计算并集
2. **部门层级**：授权部门的数据权限自动包含其所有下级部门的数据

## 快速开始

### 1. 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

### 2. 数据库初始化
```sql
-- 创建数据库
CREATE DATABASE permission_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 执行建表脚本
source src/main/resources/db/schema.sql
```

### 3. 配置文件
修改 `src/main/resources/application.yml` 中的数据库和Redis连接信息

### 4. 启动应用
```bash
mvn spring-boot:run
```

### 5. 访问接口
应用启动后，可通过以下地址访问：
- 权限判断：http://localhost:8080/api/permission/checkAccess
- 资源列表：http://localhost:8080/api/resource/list

## 缓存机制

系统使用Redis缓存以下数据：
- 用户组织关系：`user:orgs:{userId}`
- 用户组关系：`user:groups:{userId}`
- 组织子节点：`org:children:{orgId}`
- 权限判断结果：`permission:{userId}:{resourceKey}:{action}`

缓存时间：30分钟

## 扩展说明

### 新增资源类型
1. 在 `sys_resource_type` 表中添加新的资源类型
2. 创建资源记录并绑定已有策略
3. 无需修改代码逻辑

### 新增权限策略
1. 在 `sys_policy` 表中添加新策略
2. 设置策略支持的权限类型（access/visibility/dataFilter）
3. 资源绑定新策略即可使用

## 注意事项

1. 权限判断接口已添加缓存，修改授权后会自动清除缓存
2. 部门层级授权会自动包含所有下级部门
3. Deny权限优先于Allow权限
4. 数据权限仅适用于API接口资源
5. 所有权限操作建议记录操作日志

## License

MIT

