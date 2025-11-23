# 前端快速启动指南

## 前置条件

1. **Node.js 16+**
   ```bash
   node -v
   ```

2. **npm 或 yarn**
   ```bash
   npm -v
   # 或
   yarn -v
   ```

## 安装步骤

### 1. 安装依赖

```bash
cd frontend
npm install
```

如果网络较慢，可以使用国内镜像：

```bash
npm install --registry=https://registry.npmmirror.com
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

构建产物在 `dist` 目录，可以部署到任何静态文件服务器。

## 开发说明

### 后端服务配置

确保后端服务运行在 `http://localhost:8080`，前端已配置代理。

如需修改后端地址，编辑 `vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://your-backend-url:8080',
      changeOrigin: true
    }
  }
}
```

### 页面路由

- `/` - 自动重定向到资源列表页
- `/resource/list` - 资源管理列表页
- `/resource/authorization/:id` - 资源授权详情页

### 功能测试

1. **资源列表页**
   - 查看所有资源
   - 使用搜索框搜索资源
   - 使用筛选器按类型和策略筛选
   - 点击"进入授权"按钮

2. **资源授权详情页**
   - 查看资源信息
   - 添加使用权限授权（Allow/Deny）
   - 添加数据权限授权（仅API接口）
   - 删除授权记录
   - 保存授权配置

## 常见问题

### 1. 依赖安装失败

**问题：** `npm install` 失败

**解决：**
- 使用国内镜像：`npm install --registry=https://registry.npmmirror.com`
- 清除缓存：`npm cache clean --force`
- 删除 `node_modules` 和 `package-lock.json` 后重新安装

### 2. 端口被占用

**问题：** 3000 端口已被占用

**解决：** 修改 `vite.config.js` 中的端口：

```javascript
server: {
  port: 3001  // 改为其他端口
}
```

### 3. 无法连接后端

**问题：** API 请求失败

**解决：**
- 确保后端服务已启动
- 检查后端服务地址和端口
- 检查浏览器控制台的错误信息
- 检查 CORS 配置

### 4. 页面空白

**问题：** 页面加载后显示空白

**解决：**
- 打开浏览器开发者工具查看控制台错误
- 检查路由配置是否正确
- 检查组件导入路径是否正确

## 开发技巧

### 1. 热更新

Vite 支持热模块替换（HMR），修改代码后会自动刷新页面。

### 2. 代码格式化

建议使用 Prettier 或 ESLint 进行代码格式化。

### 3. 组件开发

- 使用 `<script setup>` 语法
- 使用 Element Plus 组件库
- 保持组件单一职责

### 4. API 调用

- 所有 API 调用通过 `src/api` 目录下的文件
- 使用统一的请求拦截器处理错误
- 使用统一的响应格式

## 下一步

1. 根据实际需求调整 UI 样式
2. 添加更多交互功能
3. 优化用户体验
4. 添加单元测试
5. 添加 E2E 测试

