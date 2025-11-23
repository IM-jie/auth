# 快速启动指南

## 前置条件

1. **JDK 1.8+**
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **MySQL 8.0+**
   ```bash
   mysql --version
   ```

4. **Redis 5.0+**（可选，用于缓存）
   ```bash
   redis-cli --version
   ```

## 安装步骤

### 1. 创建数据库

```sql
CREATE DATABASE permission_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 执行建表脚本

```bash
mysql -u root -p permission_db < src/main/resources/db/schema.sql
```

### 3. 导入测试数据（可选）

```bash
mysql -u root -p permission_db < src/main/resources/db/test-data.sql
```

### 4. 修改配置文件

编辑 `src/main/resources/application.yml`，修改数据库和Redis连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/permission_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password  # 如果有密码
```

### 5. 编译项目

```bash
mvn clean compile
```

### 6. 启动应用

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package
java -jar target/permission-service-1.0.0.jar
```

### 7. 验证启动

访问健康检查接口（如果配置了）或直接测试权限接口：

```bash
# 测试权限判断接口
curl -X POST http://localhost:8080/api/permission/checkAccess \
  -H "Content-Type: application/json" \
  -d '{
    "subjectId": 1,
    "resourceType": "API",
    "resourceKey": "api_user_list",
    "action": "USE"
  }'
```

## 测试用例

### 1. 权限判断测试

```bash
# 测试用户1对用户列表接口的USE权限
curl -X POST http://localhost:8080/api/permission/checkAccess \
  -H "Content-Type: application/json" \
  -d '{
    "subjectId": 2,
    "resourceType": "API",
    "resourceKey": "api_user_list",
    "action": "USE"
  }'
```

预期响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "permitted": true,
    "message": "有权限"
  }
}
```

### 2. 获取授权资源列表

```bash
# 获取用户1可见的报表列表
curl "http://localhost:8080/api/permission/getAuthorizedList?subjectId=2&resourceType=REPORT&action=VISIBILITY"
```

### 3. 获取数据权限范围

```bash
# 获取用户1在用户列表接口上的数据权限范围
curl "http://localhost:8080/api/permission/getDataScope?subjectId=2&resourceKey=api_user_list"
```

### 4. 查询资源列表

```bash
# 查询所有API资源
curl "http://localhost:8080/api/resource/list?resourceType=API&pageNum=1&pageSize=10"
```

### 5. 获取资源授权详情

```bash
# 获取资源ID为1的授权详情
curl "http://localhost:8080/api/resource/1/authorization"
```

## 常见问题

### 1. 数据库连接失败

- 检查MySQL服务是否启动
- 检查数据库用户名密码是否正确
- 检查数据库是否已创建

### 2. Redis连接失败

- 如果未安装Redis，可以注释掉Redis相关配置
- 或者安装Redis并启动服务

### 3. 端口被占用

修改 `application.yml` 中的端口：

```yaml
server:
  port: 8081  # 改为其他端口
```

### 4. MyBatis映射文件找不到

确保 `src/main/resources/mapper/` 目录下有对应的XML文件，并且 `application.yml` 中配置了：

```yaml
mybatis:
  mapper-locations: classpath:mapper/*.xml
```

## 下一步

1. 根据实际业务需求，添加更多资源类型和权限策略
2. 集成到现有业务系统中，通过API调用权限服务
3. 配置日志和监控，确保系统稳定运行
4. 根据实际负载情况，调整缓存策略和数据库连接池参数

