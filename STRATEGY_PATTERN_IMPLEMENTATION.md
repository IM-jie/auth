# 策略模式实现说明

## 概述

使用策略模式重构了授权创建、更新、删除和查询的逻辑，消除了大量的 if-else 判断，提高了代码的可维护性和可扩展性。

## 设计结构

### 1. 策略接口 (`AuthorizationStrategy`)

定义了授权策略的统一接口，包含以下方法：

- `getAuthType()` - 获取策略支持的授权类型
- `createAuthorization(AuthorizationDTO)` - 创建授权
- `updateAuthorization(AuthorizationDTO)` - 更新授权
- `deleteAuthorization(Long)` - 删除授权
- `getAuthorizationById(Long)` - 根据ID查询授权

### 2. 具体策略实现

#### AccessAuthorizationStrategy
- **授权类型**: ACCESS（使用权限）
- **功能**: 处理使用权限授权（Allow/Deny）的创建、更新、删除、查询
- **使用Mapper**: ResourceAuthorizationMapper

#### DataAuthorizationStrategy
- **授权类型**: DATA（数据权限）
- **功能**: 处理数据权限授权的创建、更新、删除、查询
- **使用Mapper**: DataAuthorizationMapper

### 3. 策略工厂 (`AuthorizationStrategyFactory`)

- **职责**: 根据授权类型获取对应的策略实现
- **实现方式**: 
  - 使用 `@PostConstruct` 在初始化时自动扫描所有策略实现
  - 使用 Map 存储授权类型到策略的映射
  - 提供 `getStrategy(String authType)` 方法获取策略

## 代码结构

```
com.auth.permission.strategy/
├── AuthorizationStrategy.java          # 策略接口
├── AccessAuthorizationStrategy.java    # 使用权限策略实现
├── DataAuthorizationStrategy.java     # 数据权限策略实现
└── AuthorizationStrategyFactory.java  # 策略工厂
```

## 重构前后对比

### 重构前（使用 if-else）

```java
public void createAuthorization(AuthorizationDTO dto) {
    if ("ACCESS".equals(dto.getAuthType())) {
        // 创建使用权限授权
        ResourceAuthorization auth = new ResourceAuthorization();
        // ... 设置属性
        resourceAuthorizationMapper.insert(auth);
    } else if ("DATA".equals(dto.getAuthType())) {
        // 创建数据权限授权
        DataAuthorization auth = new DataAuthorization();
        // ... 设置属性
        dataAuthorizationMapper.insert(auth);
    } else {
        throw new RuntimeException("授权类型不正确");
    }
}
```

**问题**:
- 代码重复
- 难以扩展（新增授权类型需要修改多处）
- 违反开闭原则

### 重构后（使用策略模式）

```java
public void createAuthorization(AuthorizationDTO dto) {
    AuthorizationStrategy strategy = strategyFactory.getStrategy(dto.getAuthType());
    strategy.createAuthorization(dto);
}
```

**优势**:
- 代码简洁
- 易于扩展（新增授权类型只需添加新的策略实现）
- 符合开闭原则
- 职责清晰，每个策略只处理一种授权类型

## 使用方式

### 1. 创建授权

```java
AuthorizationDTO dto = new AuthorizationDTO();
dto.setAuthType("ACCESS");
dto.setResourceId(1L);
// ... 设置其他属性

authorizationService.createAuthorization(dto);
```

内部流程：
1. `AuthorizationService.createAuthorization()` 被调用
2. 通过 `strategyFactory.getStrategy("ACCESS")` 获取 `AccessAuthorizationStrategy`
3. 调用策略的 `createAuthorization()` 方法
4. 策略内部处理具体的创建逻辑

### 2. 更新授权

```java
AuthorizationDTO dto = new AuthorizationDTO();
dto.setId(1L);
dto.setAuthType("DATA");
// ... 设置其他属性

authorizationService.updateAuthorization(dto);
```

### 3. 删除授权

```java
authorizationService.deleteAuthorization("ACCESS", 1L);
```

### 4. 查询授权

```java
Map<String, Object> auth = authorizationService.getAuthorization("DATA", 1L);
```

## 扩展新授权类型

如果需要新增一种授权类型（例如：时间权限），只需：

1. **创建新的策略实现类**

```java
@Component
public class TimeAuthorizationStrategy implements AuthorizationStrategy {
    
    @Override
    public String getAuthType() {
        return "TIME";
    }
    
    @Override
    public Object createAuthorization(AuthorizationDTO dto) {
        // 实现时间权限的创建逻辑
    }
    
    // 实现其他方法...
}
```

2. **在 Constants 中添加常量**

```java
public static final String AUTH_TYPE_TIME = "TIME";
```

3. **完成！**

策略工厂会自动扫描并注册新的策略，无需修改其他代码。

## 设计模式优势

### 1. 开闭原则 (Open-Closed Principle)
- **对扩展开放**: 可以轻松添加新的授权类型策略
- **对修改关闭**: 不需要修改现有的代码

### 2. 单一职责原则 (Single Responsibility Principle)
- 每个策略类只负责一种授权类型的处理
- 职责清晰，易于理解和维护

### 3. 依赖倒置原则 (Dependency Inversion Principle)
- `AuthorizationService` 依赖于 `AuthorizationStrategy` 接口
- 不依赖于具体的策略实现

### 4. 策略模式的优势
- **消除条件判断**: 不再需要大量的 if-else
- **提高可维护性**: 每种授权类型的逻辑独立
- **提高可测试性**: 可以单独测试每个策略
- **提高可扩展性**: 新增授权类型不影响现有代码

## 注意事项

1. **策略注册**
   - 所有策略实现类必须使用 `@Component` 注解
   - 策略工厂会在初始化时自动扫描并注册

2. **授权类型常量**
   - 新增授权类型时，需要在 `Constants` 中添加常量
   - 策略的 `getAuthType()` 方法应返回常量值

3. **异常处理**
   - 如果传入不支持的授权类型，策略工厂会抛出异常
   - 策略内部应处理业务异常（如记录不存在）

4. **事务管理**
   - 事务注解在 `AuthorizationService` 的方法上
   - 策略实现类不需要添加事务注解

## 测试建议

### 单元测试

```java
@Test
public void testAccessAuthorizationStrategy() {
    AccessAuthorizationStrategy strategy = new AccessAuthorizationStrategy();
    // 测试创建、更新、删除、查询
}

@Test
public void testDataAuthorizationStrategy() {
    DataAuthorizationStrategy strategy = new DataAuthorizationStrategy();
    // 测试创建、更新、删除、查询
}
```

### 集成测试

```java
@Test
public void testCreateAuthorization() {
    AuthorizationDTO dto = new AuthorizationDTO();
    dto.setAuthType("ACCESS");
    // ... 设置属性
    
    authorizationService.createAuthorization(dto);
    // 验证结果
}
```

## 总结

通过使用策略模式，我们成功地：
- ✅ 消除了大量的 if-else 判断
- ✅ 提高了代码的可维护性
- ✅ 提高了代码的可扩展性
- ✅ 符合面向对象设计原则
- ✅ 使代码结构更清晰

这种设计使得系统更容易维护和扩展，是良好的软件工程实践。

