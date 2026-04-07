# nx-starter

基于 Spring Boot 3.5 的可复用 Starter 组件库。

## 项目简介

nx-starter 是一个独立的 Spring Boot Starter 组件库项目，采用 Maven 多模块架构。它提供了一系列可复用的功能模块，可被多个业务项目通过 Maven 依赖引入使用。

**项目定位**：
- 独立于业务项目的组件库
- 位于 `E:/www/nx-starter/`（独立 Git 仓库）
- 可被多个项目（如 Nexus）通过 Maven 依赖复用

## 技术栈

- **Java**: 21（启用虚拟线程）
- **Spring Boot**: 3.5.9
- **构建工具**: Maven 3.9+

## 模块列表

| 模块 | 说明 | 依赖 |
|------|------|------|
| `nx-starter-bom` | BOM 模块，统一管理所有 starter 版本 | - |
| `nx-starter-core` | 核心工具类、统一返回结果 `R<T>`、常量、异常 | - |
| `nx-starter-web` | Web 工具、全局异常处理 | core |
| `nx-starter-mybatis` | MyBatis-Plus 集成、分页 | core, web |
| `nx-starter-redis` | Redis 和 Redisson 集成 | core |
| `nx-starter-satoken` | Sa-Token 权限认证 | core, redis |
| `nx-starter-oss` | 对象存储（S3 协议） | core |
| `nx-starter-excel` | Excel 导入导出（FastExcel） | core, web |
| `nx-starter-log` | 操作日志、登录日志 | core, web, satoken |
| `nx-starter-idempotent` | 幂等性（防重复提交） | core, web, redis |
| `nx-starter-ratelimiter` | 接口限流 | core, redis |
| `nx-starter-sensitive` | 数据脱敏 | core |

## 快速开始

### 1. 在业务项目中引入 BOM

在业务项目的 `pom.xml` 中引入 nx-starter-bom：

```xml
<dependencyManagement>
    <dependencies>
        <!-- nx-starter BOM -->
        <dependency>
            <groupId>com.yunqi.starter</groupId>
            <artifactId>nx-starter-bom</artifactId>
            <version>1.0.0-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 2. 添加需要的 Starter 依赖

```xml
<dependencies>
    <!-- 核心模块（必需） -->
    <dependency>
        <groupId>com.yunqi.starter</groupId>
        <artifactId>nx-starter-core</artifactId>
    </dependency>
    
    <!-- Web 支持 -->
    <dependency>
        <groupId>com.yunqi.starter</groupId>
        <artifactId>nx-starter-web</artifactId>
    </dependency>
    
    <!-- MyBatis-Plus 集成 -->
    <dependency>
        <groupId>com.yunqi.starter</groupId>
        <artifactId>nx-starter-mybatis</artifactId>
    </dependency>
    
    <!-- Redis 支持 -->
    <dependency>
        <groupId>com.yunqi.starter</groupId>
        <artifactId>nx-starter-redis</artifactId>
    </dependency>
    
    <!-- Sa-Token 权限认证 -->
    <dependency>
        <groupId>com.yunqi.starter</groupId>
        <artifactId>nx-starter-satoken</artifactId>
    </dependency>
    
    <!-- 其他模块按需引入... -->
</dependencies>
```

## 构建项目

```bash
# 编译
mvn clean compile

# 打包安装到本地仓库
mvn clean install

# 打包（跳过测试）
mvn clean package

# 查看依赖树
mvn dependency:tree
```

## 核心功能

### 统一返回结果

使用 `R<T>` 封装 API 响应：

```java
// 成功响应
return R.ok(data);
return R.ok("自定义消息", data);

// 失败响应
return R.fail("错误消息");
return R.fail(400, "参数错误");
```

### 核心注解

- `@SaCheckPermission("权限标识")` - 权限校验
- `@Log(title = "操作", businessType = BusinessType.INSERT)` - 操作日志
- `@RepeatSubmit` - 防重复提交
- `@RateLimiter` - 接口限流
- `@Sensitive(strategy = SensitiveStrategy.PHONE)` - 数据脱敏

### 实体基类

```java
@Data
public class SysUser extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long userId;
    
    private String userName;
    // ... 其他字段
}
```

`BaseEntity` 提供以下公共字段：
- `createBy` / `createTime` - 创建者/创建时间
- `updateBy` / `updateTime` - 更新者/更新时间
- `delFlag` - 逻辑删除标志
- `remark` - 备注
- `params` - 请求参数（非持久化）
- `searchValue` - 搜索值（非持久化）

## 项目关系

```
nx-starter (组件库)
    │
    ├── nx-starter-bom (版本管理)
    ├── nx-starter-core (核心)
    ├── nx-starter-web (Web)
    ├── nx-starter-mybatis (ORM)
    └── ... (其他模块)
    │
    │  Maven 依赖
    ▼
Nexus (业务项目)
    ├── 引入 nx-starter-* 作为依赖
    └── 实现具体业务逻辑
```

## 相关项目

1. **nx-starter**（当前项目）- 可复用的 Spring Boot Starter 组件库
2. **Nexus** - 基于 nx-starter 构建的管理系统项目
3. **RuoYi-Vue-Plus** - 开源参考项目（功能设计参考）

## 许可证

[待补充]
