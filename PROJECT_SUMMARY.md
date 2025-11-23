# 统一权限管理系统 - 项目总结

## 项目概述

本项目是一个完整的统一权限管理系统，包含后端服务（Spring Boot）和前端页面（Vue 3），实现了需求文档中的所有功能。

## 项目结构

```
auth/
├── frontend/                    # 前端项目（Vue 3）
│   ├── src/
│   │   ├── api/                # API接口封装
│   │   ├── views/              # 页面组件
│   │   ├── router/             # 路由配置
│   │   └── ...
│   ├── package.json
│   └── vite.config.js
│
├── src/main/
│   ├── java/com/auth/permission/
│   │   ├── controller/         # 控制器层
│   │   ├── service/            # 服务层
│   │   ├── mapper/             # MyBatis Mapper
│   │   ├── entity/             # 实体类
│   │   └── ...
│   └── resources/
│       ├── db/                 # 数据库脚本
│       └── mapper/             # MyBatis XML
│
├── pom.xml                     # Maven配置
├── README.md                   # 后端说明文档
└── QUICKSTART.md              # 后端快速启动
```

## 核心功能实现

### 后端功能 ✅

1. **权限判断接口**
   - `POST /api/permission/checkAccess` - 判断用户对资源的权限
   - 支持 Allow/Deny 规则，Deny 优先

2. **权限列表接口**
   - `GET /api/permission/getAuthorizedList` - 获取用户拥有权限的资源列表

3. **数据权限接口**
   - `GET /api/permission/getDataScope` - 获取用户在API资源上的数据权限范围
   - 支持部门层级自动包含

4. **资源管理接口**
   - `GET /api/resource/list` - 资源列表查询（支持搜索、筛选、分页）
   - `GET /api/resource/{id}/authorization` - 获取资源授权详情
   - `POST /api/resource/authorization` - 保存资源授权

### 前端功能 ✅

1. **资源管理列表页**
   - 资源列表展示
   - 搜索功能（按名称/描述）
   - 筛选功能（按资源类型、权限策略）
   - 分页显示
   - 进入授权操作

2. **资源授权详情页**
   - 资源信息展示
   - 使用权限授权管理（Allow/Deny）
   - 数据权限授权管理（仅API接口策略显示）
   - 添加/删除授权记录
   - 保存授权配置

## 技术栈

### 后端
- Spring Boot 2.7.14
- MyBatis 2.3.1
- MySQL 8.0
- Redis（缓存）
- Druid（连接池）

### 前端
- Vue 3.3.4
- Vue Router 4.2.5
- Element Plus 2.4.4
- Axios 1.6.2
- Vite 5.0.8

## 快速启动

### 1. 启动后端服务

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE permission_db;

# 执行建表脚本
mysql -u root -p permission_db < src/main/resources/db/schema.sql

# 可选：导入测试数据
mysql -u root -p permission_db < src/main/resources/db/test-data.sql

# 修改配置文件 application.yml
# 配置数据库和Redis连接信息

# 启动服务
mvn spring-boot:run
```

后端服务运行在：http://localhost:8080

### 2. 启动前端服务

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务运行在：http://localhost:3000

## 功能演示

### 1. 资源管理列表页

访问 http://localhost:3000/resource/list

- 查看所有资源
- 使用搜索框搜索资源（如：输入"用户"）
- 使用筛选器按类型筛选（如：选择"表转接口"）
- 点击"进入授权"按钮进入授权页面

### 2. 资源授权详情页

访问 http://localhost:3000/resource/authorization/1

- 查看资源信息
- 点击"添加授权"按钮添加使用权限授权
- 填写授权表单（授权对象类型、ID、权限类型等）
- 如果是API接口，可以添加数据权限授权
- 点击"保存授权"保存配置

### 3. API接口测试

使用 Postman 或 curl 测试后端接口：

```bash
# 权限判断
curl -X POST http://localhost:8080/api/permission/checkAccess \
  -H "Content-Type: application/json" \
  -d '{
    "subjectId": 1,
    "resourceType": "API",
    "resourceKey": "api_user_list",
    "action": "USE"
  }'

# 获取授权资源列表
curl "http://localhost:8080/api/permission/getAuthorizedList?subjectId=2&resourceType=REPORT&action=VISIBILITY"

# 获取数据权限范围
curl "http://localhost:8080/api/permission/getDataScope?subjectId=2&resourceKey=api_user_list"
```

## 核心设计亮点

### 1. 权限策略体系

- 策略与资源解耦，易于扩展
- 支持三种策略类型：API接口策略、数据源策略、可见性策略
- 新增资源只需绑定已有策略，无需修改代码

### 2. Deny优先规则

- 禁用权限优先于允许权限
- 用户被禁用后，无论之前是否有允许权限，最终都以禁用为准

### 3. 部门层级授权

- 支持无限级部门层级结构
- 授权上级部门时，自动包含所有下级部门的数据权限
- 使用 `org_path` 字段实现高效的层级查询

### 4. 数据权限并集计算

- 数据权限按所有授权对象（用户、部门、用户组）计算并集
- 支持多种数据范围类型：部门、用户、用户组

### 5. 高性能缓存

- 使用 Redis 缓存权限判断结果
- 缓存用户组织关系和用户组关系
- 缓存组织子节点关系
- 修改授权后自动清除相关缓存

## 数据库设计

### 核心表

1. **sys_user** - 用户表
2. **sys_organization** - 组织（部门）表（支持层级）
3. **sys_group** - 用户组表
4. **sys_resource** - 资源表
5. **sys_policy** - 权限策略表
6. **sys_resource_authorization** - 资源权限授权表（Allow/Deny）
7. **sys_data_authorization** - 数据权限授权表（仅API接口）

### 关键设计

- 使用 `org_path` 字段存储部门路径，格式：`/一级/二级/三级`
- 使用 `subject_type` 和 `subject_id` 实现统一的授权对象设计
- 使用 `effective_time` 和 `expire_time` 支持授权时效性

## 扩展说明

### 新增资源类型

1. 在 `sys_resource_type` 表中添加新资源类型
2. 创建资源记录并绑定已有策略
3. 无需修改代码逻辑

### 新增权限策略

1. 在 `sys_policy` 表中添加新策略
2. 设置策略支持的权限类型（access/visibility/dataFilter）
3. 资源绑定新策略即可使用

### 新增授权对象类型

1. 创建对应的表（如：角色表）
2. 在授权表中使用新的 `subject_type` 值
3. 修改权限判断逻辑，支持新的授权对象类型

## 注意事项

1. **授权对象名称显示**
   - 前端当前显示为 `ID: xxx`，实际应该查询名称
   - 需要后端提供查询接口或在前端维护映射关系

2. **操作人ID**
   - 当前硬编码为 `1`，实际应该从登录信息获取
   - 需要集成认证系统

3. **缓存策略**
   - 权限判断结果缓存30分钟
   - 修改授权后会自动清除缓存
   - 可根据实际需求调整缓存时间

4. **性能优化**
   - 权限判断接口已添加缓存
   - 部门层级查询使用路径前缀匹配
   - 建议对高频查询添加索引

## 后续优化建议

- [ ] 添加用户/组织/用户组选择器（支持搜索）
- [ ] 添加授权对象名称查询接口
- [ ] 添加登录认证功能
- [ ] 添加权限操作日志查看页面
- [ ] 优化移动端适配
- [ ] 添加数据可视化图表
- [ ] 添加单元测试和集成测试
- [ ] 添加接口文档（Swagger）
- [ ] 添加权限批量操作功能
- [ ] 添加权限导入导出功能

## 文档说明

- `README.md` - 后端项目说明
- `QUICKSTART.md` - 后端快速启动指南
- `frontend/README.md` - 前端项目说明
- `frontend/QUICKSTART.md` - 前端快速启动指南
- `src/main/resources/db/schema.sql` - 数据库建表脚本
- `src/main/resources/db/test-data.sql` - 测试数据脚本

## License

MIT

