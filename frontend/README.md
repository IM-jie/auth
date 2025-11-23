# 统一权限管理系统 - 前端

基于 Vue 3 + Element Plus 实现的统一权限管理系统前端页面。

## 功能特性

- ✅ 资源管理列表页：支持搜索、筛选、分页
- ✅ 资源授权详情页：支持使用权限和数据权限授权
- ✅ 动态表单：根据资源策略动态显示授权区域
- ✅ 现代化UI：使用 Element Plus 组件库
- ✅ 响应式设计：适配不同屏幕尺寸

## 技术栈

- Vue 3.3.4
- Vue Router 4.2.5
- Element Plus 2.4.4
- Axios 1.6.2
- Vite 5.0.8

## 项目结构

```
frontend/
├── index.html                 # HTML入口
├── package.json               # 项目配置
├── vite.config.js            # Vite配置
├── src/
│   ├── main.js               # 应用入口
│   ├── App.vue               # 根组件
│   ├── style.css             # 全局样式
│   ├── api/                  # API接口
│   │   ├── request.js        # Axios封装
│   │   ├── permission.js     # 权限接口
│   │   └── resource.js      # 资源接口
│   ├── router/               # 路由配置
│   │   └── index.js
│   └── views/                # 页面组件
│       ├── ResourceList.vue          # 资源管理列表页
│       └── ResourceAuthorization.vue # 资源授权详情页
```

## 快速开始

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

构建产物在 `dist` 目录。

## 页面说明

### 1. 资源管理列表页 (`/resource/list`)

**功能：**
- 资源列表展示
- 按名称/描述搜索
- 按资源类型筛选
- 按权限策略筛选
- 分页显示
- 进入授权操作

**字段：**
- 资源名称
- 资源类型（数据源、表转接口、BI报表、菜单数据）
- 描述
- 权限策略
- 策略支持（使用权限、可见权限、数据权限）

### 2. 资源授权详情页 (`/resource/authorization/:id`)

**功能：**
- 资源信息展示
- 使用权限授权管理（Allow/Deny）
- 数据权限授权管理（仅API接口策略显示）
- 添加/删除授权记录
- 保存授权配置

**授权区域：**

1. **使用权限授权区**
   - 授权对象类型：用户/组织/用户组
   - 权限类型：允许(Allow) / 禁用(Deny)
   - 操作类型：使用(Use) / 可见(Visibility)
   - 生效/失效时间

2. **数据权限授权区**（仅API接口策略显示）
   - 授权对象类型：用户/组织/用户组
   - 数据范围类型：部门/用户/用户组
   - 数据范围值：JSON数组或逗号分隔的ID列表
   - 生效/失效时间

## API接口

### 资源接口

- `GET /api/resource/list` - 获取资源列表
- `GET /api/resource/:id/authorization` - 获取资源授权详情
- `POST /api/resource/authorization` - 保存资源授权

### 权限接口

- `POST /api/permission/checkAccess` - 权限判断
- `GET /api/permission/getAuthorizedList` - 获取授权资源列表
- `GET /api/permission/getDataScope` - 获取数据权限范围

## 开发说明

### 代理配置

开发环境已配置代理，将 `/api` 请求代理到后端服务 `http://localhost:8080`。

如需修改，编辑 `vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 组件说明

1. **ResourceList.vue** - 资源管理列表页
   - 使用 Element Plus Table 组件展示列表
   - 支持搜索、筛选、分页
   - 点击"进入授权"跳转到授权详情页

2. **ResourceAuthorization.vue** - 资源授权详情页
   - 使用 Element Plus Dialog 组件实现添加授权表单
   - 使用 Element Plus Table 组件展示授权列表
   - 根据资源策略动态显示数据权限授权区

### 样式定制

全局样式在 `src/style.css`，组件样式使用 scoped。

## 注意事项

1. **授权对象名称显示**
   - 当前版本显示为 `ID: xxx`，实际应该查询用户/组织/用户组名称
   - 需要后端提供查询接口或在前端维护映射关系

2. **操作人ID**
   - 当前硬编码为 `1`，实际应该从登录信息获取

3. **数据范围值格式**
   - 支持JSON数组格式：`[1, 2, 3]`
   - 支持逗号分隔格式：`1,2,3`
   - 部门授权会自动包含所有下级部门

4. **时间格式**
   - 使用 `YYYY-MM-DD HH:mm:ss` 格式
   - 可选字段，不填写表示永久有效

## 后续优化

- [ ] 添加用户/组织/用户组选择器（支持搜索）
- [ ] 添加授权对象名称查询接口
- [ ] 添加登录认证功能
- [ ] 添加权限操作日志查看
- [ ] 优化移动端适配
- [ ] 添加数据可视化图表

## License

MIT

