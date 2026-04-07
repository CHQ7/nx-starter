# nx-starter

基于 Spring Boot 3.5 的可复用 Starter 组件库，为 Yunqi 系列项目提供通用基础设施。

## 项目简介

nx-starter 是一个 Maven 多模块项目，提供了一系列开箱即用的 Spring Boot Starter 组件。这些组件封装了常用的功能模块，可被多个业务项目通过 Maven 依赖复用。

### 技术栈

| 技术 | 版本 |
|------|------|
| Java | 21（启用虚拟线程） |
| Spring Boot | 3.5.9 |
| MyBatis-Plus | 3.5.16 |
| Sa-Token | 1.44.0 |
| Redisson | 3.52.0 |
| Hutool | 5.8.43 |
| FastExcel | 1.2.0 |
| AWS S3 SDK | 2.25.0 |

## 快速开始

### 安装到本地 Maven 仓库

```bash
# 克隆项目
git clone <repository-url>
cd nx-starter

# 安装到本地仓库
mvn clean install
```

### 在项目中使用

在业务项目的 `pom.xml` 中导入 nx-starter 版本管理：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.yunqi.starter</groupId>
            <artifactId>nx-starter-core</artifactId>
            <version>1.0.0-SNAPSHOT</version>
        </dependency>
        <!-- 其他需要的模块 -->
    </dependencies>
</dependencyManagement>
```

添加具体模块依赖（无需指定版本）：

```xml
<dependency>
    <groupId>com.yunqi.starter</groupId>
    <artifactId>nx-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>com.yunqi.starter</groupId>
    <artifactId>nx-starter-mybatis</artifactId>
</dependency>
```

## 模块说明

| 模块 | 说明 | 依赖关系 |
|------|------|----------|
| **nx-starter-core** | 核心工具类、统一返回结果 `R<T>`、常量、异常 | 无（最底层） |
| **nx-starter-web** | Web 工具、全局异常处理 | core |
| **nx-starter-mybatis** | MyBatis-Plus 集成、分页、数据权限 | core, web |
| **nx-starter-redis** | Redis 和 Redisson 集成、分布式锁 | core |
| **nx-starter-satoken** | Sa-Token 权限认证、JWT 支持 | core, redis |
| **nx-starter-log** | 操作日志、登录日志 | core, web, satoken |
| **nx-starter-idempotent** | 幂等性（防重复提交） | core |
| **nx-starter-sensitive** | 数据脱敏 | core |
| **nx-starter-ratelimiter** | 接口限流、熔断 | core, redis |
| **nx-starter-excel** | Excel 导入导出（FastExcel） | core |
| **nx-starter-oss** | 对象存储（S3 协议） | core |

### 模块详解

#### nx-starter-core
核心基础模块，所有其他模块都依赖它。

- `R<T>` - 统一 API 返回结果封装
- `ServiceException` - 业务异常
- `SpringUtils` - Spring 上下文工具
- `PasswordUtils` - 密码加密工具

#### nx-starter-web
Web 层通用功能。

- `GlobalExceptionHandler` - 全局异常处理
- `ServletUtils` - Servlet 工具类

#### nx-starter-mybatis
MyBatis-Plus 集成配置。

- `BaseMapperPlus` - 增强版 BaseMapper
- `PageQuery` / `TableDataInfo` - 分页封装
- `DataPermission` - 数据权限注解
- `InjectionMetaObjectHandler` - 自动填充字段

#### nx-starter-redis
Redis 操作和分布式锁。

- `RedisUtils` - Redis 工具类
- `DistributedLockTemplate` - 分布式锁模板
- `CacheKeyBuilder` - 缓存键构建器

#### nx-starter-satoken
基于 Sa-Token 的权限认证。

- `LoginUser` - 登录用户信息
- `LoginHelper` - 登录工具类
- `SaPermissionHandler` - 权限处理器

#### nx-starter-log
操作日志和登录日志。

- `@Log` - 操作日志注解
- `SysOperLog` / `SysLoginLog` - 日志实体
- `LogAspect` - 日志切面

#### nx-starter-idempotent
幂等性和防重复提交。

- `@Idempotent` - 幂等性注解
- `@RepeatSubmit` - 防重复提交注解

#### nx-starter-sensitive
数据脱敏处理。

- `@Sensitive` - 脱敏注解
- `SensitiveStrategy` - 脱敏策略（手机号、身份证、银行卡等）

#### nx-starter-ratelimiter
接口限流和熔断。

- `@RateLimiter` - 限流注解
- `@CircuitBreaker` - 熔断注解
- 支持滑动窗口、令牌桶算法

#### nx-starter-excel
Excel 导入导出。

- `@Excel` - Excel 字段注解
- `ExcelUtil` - Excel 工具类
- 支持自定义转换器

#### nx-starter-oss
对象存储（S3 协议）。

- `OssClient` / `S3OssClient` - OSS 客户端
- `OssFactory` - 客户端工厂
- 支持分片上传、缩略图生成

## 常用命令

```bash
# 编译所有模块
mvn clean compile

# 打包并安装到本地仓库
mvn clean install

# 打包（跳过测试，默认行为）
mvn clean package

# 运行测试（需显式启用）
mvn test -DskipTests=false

# 查看依赖树
mvn dependency:tree

# 发布到远程仓库
mvn clean deploy
```

## 版本管理

项目使用 `flatten-maven-plugin` 统一管理版本号：

- 根 `pom.xml` 中定义 `${revision}` 属性
- 子模块使用 `${revision}` 引用父版本
- 发布时自动解析为具体版本号

## 依赖规则

```
core → web/redis → 其他 starter 模块 → 业务项目
```

- **core**: 无依赖，最底层
- **web**: 依赖 core
- **redis**: 依赖 core
- **mybatis**: 依赖 core, web
- **satoken**: 依赖 core, redis
- **log**: 依赖 core, web, satoken
- 其他模块: 依赖 core

## 相关项目

- **Nexus** - 业务管理系统（使用 nx-starter）
  - 位于 `E:/www/nexus/`
  - 依赖 nx-starter 组件库

## License

MIT License
