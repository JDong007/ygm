# Quickstart: 约个喵开发快速指南

**Feature**: 001-cat-care-platform  
**Date**: 2026-04-10

**仓库范围**：本工程只提供 **C 端 / App 调用的 REST API**；不包含管理端界面与任何前端页面实现。

## 环境准备

### 必需工具

| 工具 | 版本要求 | 安装方式 |
|------|-----------|----------|
| JDK | 17+ | [下载](https://adoptium.net/) |
| Maven | 3.6+ | [安装指南](https://maven.apache.org/install.html) |
| MySQL | 8.0+ | [下载](https://dev.mysql.com/downloads/) |
| Redis | 7.0+ | [下载](https://redis.io/download) |
| Nacos | 2.3+ | [下载](https://github.com/alibaba/nacos/releases) |
| IDEA | 最新版 | [下载](https://www.jetbrains.com/idea/) |

### 推荐工具

- **Git**: 用于代码版本控制
- **Postman/Apifox**: 用于 API 测试
- **Navicat/DBeaver**: 用于数据库管理
- **Redis Desktop**: 用于缓存管理

## 项目启动

### 1. 克隆仓库

```bash
git clone <repository-url>
cd ygm
```

### 2. 数据库初始化

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE ygm_cat_care DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 执行业务 DDL（与 specs 合约一致；仓库内副本见下）
mysql -u root -p ygm_cat_care < script/sql/update/update_cat_care_ygm_core.sql
```

#### 数据库初始化（脚本来源）

| 顺序 | 文件 | 说明 |
|------|------|------|
| 1 | `script/sql/update/update_cat_care_ygm_core.sql` | 由 `specs/001-cat-care-platform/contracts/sql-schema.sql` 同步；含 `CREATE DATABASE` / `USE` 与全部 `ygm_*` 表（含喵友圈五张表） |
| 2（可选） | `script/sql/update/update_cat_care_social.sql` | 占位脚本；若已执行第 1 步则社交表已存在，无需再执行 |
| 3（可选） | `script/sql/update/update_cat_care_ai_score.sql` | 占位脚本；`ygm_ai_score` 已在 core 脚本中 |
| 4（增量） | `script/sql/update/alter_ygm_pay_record.sql` | 支付流水表 `ygm_pay_record`；新建库执行 core 后若尚无该表则补跑 |

### 3. 配置 Nacos

1. 启动 Nacos 服务 (端口 8848)
2. 登录 Nacos 控制台: http://localhost:8848/nacos
3. 导入配置文件: 将 `script/config/nacos/`（主模板）或仓库根 `config/nacos/` 下的 YAML 导入到对应 namespace；**务必**在 `datasource.yml` 中维护 `datasource.cat-care`（约个喵库 `ygm_cat_care`）连接串
4. 网关路由：`ygm-mjs`、`ygm-order`、`ygm-pay`、`ygm-social`、`ygm-ai` 已加入 `script/config/nacos/-gateway.yml`、`ygm-gateway-mvc.yml` 与 `ygm-gateway.yml`（`/mjs/**`、`/order/**`、`/pay/**`、`/social/**`、`/ai/**`）；**用户扩展**经 `lb://ygm-users-service`：`/cat-profiles/**`、`/user-addresses/**`（无 Strip），以及 **`/api/v1/user/**`**（`StripPrefix=3` → 与上同路径）。另提供 **`/api/v1/mjs/**`、`/api/v1/order/**`、`/api/v1/pay/**`、`/api/v1/social/**`、`/api/v1/ai/**`**（`StripPrefix=3`）。**支付异步通知**白名单：`/pay/notify/**`、`/api/v1/pay/notify/**`（无登录态）。更新 Nacos 后需发布网关配置

#### 必需配置文件

| 配置文件 | 说明 |
|-----------|------|
| `ygm-users-service.yml` | 用户服务配置（与 `spring.application.name` 一致；含 `ygm.sensitive` 门锁 AES） |
| `ygm-mjs.yml` | 喵洁士服务配置 |
| `ygm-order.yml` | 订单服务配置 |
| `ygm-pay.yml` | 支付服务配置（`ygm.pay.*` 商户参数、异步通知公网 URL；微信需 `ygm.pay.wechat.enabled=true`） |
| `ygm-social.yml` | 社交服务配置 |
| `ygm-ai.yml` | AI 服务配置 |
| `ygm-mall.yml` | 商城服务配置 |
| `ygm-welfare.yml` | 公益服务配置 |
| `ygm-adoption.yml` | 领养服务配置 |

### 4. 配置 Redis

```bash
# 启动 Redis
redis-server

# 验证连接
redis-cli ping
```

### 5. 配置应用启动参数

每个服务的 `application.yml` 中需配置:

```yaml
spring:
  application:
    name: ygm-user  # 各服务名称不同
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
      config:
        server-addr: 127.0.0.1:8848
        file-extension: yml
        group: DEFAULT_GROUP
        namespace: public

  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/ygm_cat_care?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull
    username: root
    password: your_password

  redis:
    host: 127.0.0.1
    port: 6379
    password:
    database: 0
```

### 6. 启动服务

#### 按启动顺序启动各模块

```bash
# 1. 启动网关 (必须先启动)
cd ygm-gateway
mvn spring-boot:run
# 网关端口: 8080

# 2. 启动用户服务（注册名以 Nacos 为准，常见为 ygm-users-service）
cd ../ygm-modules/ygm-user
mvn spring-boot:run
# 端口: 9204（见各模块 application.yml）

# 3. 启动喵洁士服务 (ygm-mjs)
cd ../ygm-mjs
mvn spring-boot:run
# 端口: 9202

# 4. 启动订单服务 (ygm-order)
cd ../ygm-order
mvn spring-boot:run
# 端口: 9205

# 5. 启动支付服务 (ygm-pay，订单 Dubbo 调预下单、回调写订单须有本实例)
cd ../ygm-pay
mvn spring-boot:run
# 端口: 9210；网关 /pay/** → StripPrefix 后为 /notify/alipay、/notify/wechat

# 6. 启动喵友圈服务 (ygm-social)
cd ../ygm-social
mvn spring-boot:run
# 端口: 9203；网关前缀 /social/** → StripPrefix 后为 /moments、/likes 等

# 7. 启动 AI 服务 (ygm-ai)
cd ../ygm-ai
mvn spring-boot:run
# 端口: 9200；网关前缀 /ai/** → StripPrefix 后为 /cat-score/...
```

### 7. 验证服务启动

```bash
# 检查各服务是否注册到 Nacos（服务名以各模块 spring.application.name 为准）
curl "http://localhost:8848/nacos/v1/ns/instanceList?serviceName=ygm-users-service"
curl "http://localhost:8848/nacos/v1/ns/instanceList?serviceName=ygm-mjs"
curl "http://localhost:8848/nacos/v1/ns/instanceList?serviceName=ygm-order"
curl "http://localhost:8848/nacos/v1/ns/instanceList?serviceName=ygm-pay"

# 通过网关访问（前缀以实际网关 global-prefix 为准，如 /prod-api）
# curl http://localhost:8080/prod-api/auth/...

# 约个喵：无版本路径（StripPrefix=1）
# curl http://localhost:8080/prod-api/mjs/cleaner-profile
# curl http://localhost:8080/prod-api/order/orders/1

# 约个喵：经网关直连用户扩展（无版本前缀）
# curl http://localhost:8080/prod-api/cat-profiles
# 约个喵：API v1（StripPrefix=3，与上列并存）
# curl http://localhost:8080/prod-api/api/v1/mjs/cleaner-profile
# curl http://localhost:8080/prod-api/api/v1/user/cat-profiles
# curl http://localhost:8080/prod-api/api/v1/social/moments/feed?pageNum=1&pageSize=5

# 敏感字段：用户服务设置 YGM_SENSITIVE_AES_KEY 或 ygm.sensitive.aes-key（16/24/32 字符）后，门锁密码落库为 AES 密文
```

**Swagger / OpenAPI**：各业务模块端口见上文启动步骤（如用户 `9208`、订单 `9213`）。浏览器打开 `http://localhost:<port>/doc.html`；多分组时选分组如 `ygm-order`、`ygm-mjs`。

**`ygm_sys_config`**：应用代码当前仅读取 `mjs_level_thresholds`（喵洁士等级阈值）；其余种子键见 `contracts/sql-schema.sql` 中 `INSERT`，供运营或后续功能接入。

### 契约测试

- **OpenAPI**：`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`（C 端路径与 `R` 响应包络；与网关 Strip 后服务内路径一致）。**契约 YAML 与运行时校验副本须保持同步**：以 specs 下文件为准；`ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/openapi-app-cat-care.yaml` 从 classpath 加载，应与 specs **逐字一致**（可用 `cp specs/.../openapi-app-cat-care.yaml ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/` 覆盖）。修改契约后务必执行覆盖并跑各模块 `contract` 测试。
- **自动化**：各约个喵模块 `src/test/java/**/contract/` 下 `MockMvc` + `@WebMvcTest`，并通过 `ygm-cat-care-contract-tools`（swagger-request-validator）按 OpenAPI 严格校验响应及部分 POST 请求体。契约测试类须带 `@Tag("dev")`，与根 POM 中 Surefire 按 `groups=${profiles.active}` 筛选一致。仓库根默认 `skipTests=true`，手工跑约个喵测试请加 `-DskipTests=false`（`ci_cat_care_verify.sh` 已包含）。在单模块目录执行 `mvn test -DskipTests=false` 亦可（勿依赖仓库根 `-am`，除非已修复父工程可选模块）。
- **一致性脚本**：在仓库根执行 `bash script/check_cat_care_contracts.sh`，仅校验 OpenAPI 双份与 `sql-schema.sql` / `update_cat_care_ygm_core.sql` 是否逐字一致；失败时按终端 diff 同步后再提交。
- **本地一键（与 CI 相同）**：仓库根执行 `bash script/ci_cat_care_verify.sh`，顺序为上述一致性检查 + 约个喵相关模块 `mvn test`（命令与 `.github/workflows/cat-care-contracts.yml` 共用，勿在 workflow 里再抄一份 `mvn -pl`）。
- **CI**：每次 **push** 与 **pull_request** 都会跑该工作流（内部调用 `ci_cat_care_verify.sh`）；亦可在 Actions 里 **workflow_dispatch** 手动触发。失败时可在对应 Run 的 **Artifacts** 中下载 Surefire 报告。仓库启用 Dependabot 后，`.github/dependabot.yml` 会按周提议更新 `github-actions`（如 `actions/checkout`）。

## 开发指南

### 代码结构规范

```
ygm-modules/{module-name}/
├── src/main/java/com/ygm/{domain}/
│   ├── controller/    # 控制器层 (@RestController)
│   ├── service/       # 服务层 (@Service)
│   ├── mapper/        # 持久层 (@Mapper)
│   └── domain/         # 实体类 (DO, BO, VO)
├── src/main/resources/
│   ├── mapper/        # MyBatis XML 文件
│   └── application.yml  # 配置文件
└── src/test/java/       # 单元测试
```

### 实体类命名规范

| 类型 | 命名规范 | 示例 |
|------|-----------|------|
| 数据库对象 | {Table} | `User`, `MjsProfile` |
| 业务对象 | {Table}Bo | `UserBo`, `OrderBo` |
| 视图对象 | {Table}Vo | `UserVo`, `OrderVo` |
| 数据传输对象 | {Table}Dto | `LoginDto`, `OrderDto` |

### 开发流程

#### 创建新功能步骤

1. **定义接口**
   - 在对应的 Controller 中创建 REST 接口
   - 添加 `@SaCheckPermission` 权限注解
   - 添加 `@Log` 日志注解

2. **创建实体**
   - 在 domain 包下创建实体类
   - 使用 Lombok 注解简化代码
   - 添加 `@TableName` 注解指定表名

3. **创建 Mapper**
   - 继承 `BaseMapper<T>`
   - 在 resources/mapper 下创建 XML 文件
   - 定义 SQL 语句

4. **编写测试**
   - 创建对应的 Service 测试类
   - 使用 `@MockBean` 模拟依赖
   - 编写单元测试用例

#### 示例代码

**Controller 层**:
```java
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController extends BaseController {
    
    private final IUserService userService;
    
    @SaCheckPermission("user:users:list")
    @GetMapping("/list")
    public TableDataInfo<UserVo> list(UserBo bo, PageQuery pageQuery) {
        return userService.queryPageList(bo, pageQuery);
    }
}
```

**Service 层**:
```java
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {
    
    private final UserMapper userMapper;
    
    @Override
    public TableDataInfo<UserVo> queryPageList(UserBo bo, PageQuery pageQuery) {
        return PageHelper.startPage()
            .doSelect(() -> userMapper.selectList(bo))
            .buildTableDataInfo(pageQuery);
    }
}
```

**Mapper XML**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" 
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.ygm.user.mapper.UserMapper">
    <select id="selectList" resultType="com.ygm.user.domain.User">
        SELECT * FROM ygm_user
        WHERE deleted_at IS NULL
        <if test="userType != null and userType != ''">
            AND user_type = #{userType}
        </if>
        <if test="keyword != null and keyword != ''">
            AND (nickname LIKE CONCAT('%', #{keyword}, '%')
                 OR phone LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        ORDER BY created_at DESC
    </select>
</mapper>
```

### 调试技巧

#### IDEA Debug 配置

1. 打开 `Run -> Edit Configurations`
2. 添加 Remote JVM Debug 配置
3. 设置启动参数:
   ```
   -agentlib:jdwp=transport=dt_socket,host=*,server=y,suspend=n,address=*:5005
   ```
4. 启动服务后，点击 `Debug` 按钮

#### 日志查看

```bash
# 查看服务日志
tail -f logs/ygm-user.log

# 查看网关日志
tail -f logs/ygm-gateway.log
```

## 测试指南

### 单元测试

```java
@SpringBootTest
public class UserServiceTest {
    
    @Autowired
    private IUserService userService;
    
    @Test
    public void testCreateUser() {
        UserBo bo = new UserBo();
        bo.setUserName("test001");
        Long userId = userService.insertUser(bo);
        assertNotNull(userId);
    }
}
```

### 接口测试

使用 Postman 或 Apifox 测试:

1. **设置环境变量**:
   - `BASE_URL`: http://localhost:8080
   - `Authorization`: Bearer {token}

2. **导入测试集合**:
   - 可在 `contracts/` 目录下找到测试用例

3. **运行测试**:
   - 执行各个接口
   - 验证响应格式

### 压力测试

```bash
# 使用 Apache Bench
ab -n 1000 -c 100 http://localhost:8080/prod-api/users/me

# 使用 JMeter
# 创建测试计划，设置线程数和循环次数
```

## 部署指南

### Docker 部署

#### Docker Compose 配置

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: ygm_cat_care
    ports:
      - "3306:3306"
    volumes:
      - ./data/mysql:/var/lib/mysql

  redis:
    image: redis:7.0
    ports:
      - "6379:6379"

  nacos:
    image: nacos/nacos-server:2.3.0
    ports:
      - "8848:8848"
    environment:
      MODE: standalone

  gateway:
    build: ./ygm-gateway
    ports:
      - "8080:8080"
    depends_on:
      - nacos
    environment:
      NACOS_HOST: nacos
```

### 生产环境部署

1. **配置修改**:
   - 修改数据库连接信息
   - 配置 Redis 集群地址
   - 设置生产环境 Nacos 地址

2. **编译打包**:
   ```bash
   mvn clean package -Dmaven.test.skip=true
   ```

3. **部署服务**:
   - 将 `target/*.jar` 上传到服务器
   - 使用 `nohup java -jar app.jar &` 启动
   - 配置 `systemd` 或 `supervisor` 管理服务

4. **健康检查**:
   ```bash
   # 检查服务状态
   curl http://{server-ip}:8080/actuator/health
   ```

## 常见问题

### 启动失败

**问题**: 端口被占用
**解决**: 
```bash
# 查找占用端口的进程
lsof -i:8080
# 杀死进程
kill -9 <PID>
```

### 数据库连接失败

**问题**: 数据库连接超时
**解决**:
- 检查数据库是否启动
- 检查连接信息是否正确
- 检查防火墙规则

### 服务注册失败

**问题**: 服务未注册到 Nacos
**解决**:
- 检查 Nacos 配置是否正确
- 检查服务名称是否匹配
- 查看服务启动日志

### 缓存问题

**问题**: Redis 连接失败
**解决**:
- 检查 Redis 是否启动
- 检查密码配置
- 检查防火墙规则

## 下一步

完成环境配置后，可以开始开发：
1. 参考 `data-model.md` 了解数据结构
2. 参考 `contracts/` 下的 API 契约
3. 运行单元测试验证代码质量
4. 使用 Postman 测试接口功能
