# Research: 约个喵技术调研

**Feature**: 001-cat-care-platform  
**Date**: 2026-04-10

## 调研目标

基于 ygm 项目现有架构和约个喵 API 文档，调研实现各功能模块所需的技术方案。

## 现有技术栈分析

### Spring Boot 微服务架构

**优点**：
- 已有成熟的模块化结构（ygm-user, ygm-common, ygm-api）
- 支持多租户架构
- 集成了 Sa-Token、Dubbo、Redis 等组件

**适用性**：
- ✅ 用户管理模块可直接扩展现有 ygm-user
- ✅ API 模块模式适合新增业务接口
- ✅ 认证系统已有 Sa-Token 集成

### 存储方案

| 存储类型 | 用途 | 技术选型 |
|-----------|------|----------|
| 主数据库 | 业务数据 | MySQL (已有) |
| 缓存 | 会话/热点数据 | Redis (已有) |
| 文件存储 | 图片/视频 | AWS OSS (已有) |
| 全文检索 | 搜索/内容发现 | Elasticsearch (ygm-common-elasticsearch) |
| 定时任务 | TNR 捐赠到期检查 | SnailJob (已有) |

### 第三方服务集成

| 服务 | 提供商 | 集成方式 |
|------|--------|----------|
| AI 视觉识别 | 供应商A | HTTP API |
| AI 音频分析 | 供应商B | WebSocket/HTTP API |
| 人脸识别 | 阿里云/腾讯云 | SDK |
| 无犯罪记录核查 | 公安系统 | HTTP API |
| 支付系统 | 微信/支付宝 | SDK |
| 推送服务 | 极光/个推 | SDK |

## 技术方案设计

### 1. 喵洁士系统模块

**需求分析**：
- 实名认证、无犯罪记录核查
- 等级体系 (Lv1-Lv6)
- 服务日历、工作台
- "避雷针"匿名备注功能

**技术方案**：
```
新增模块: ygm-mjs

├── 实体类: MjsProfile, MjsLevel, ServiceNote
├── 服务接口: 
│   ├── 实名认证 (对接公安系统)
│   ├── 等级管理 (订单计数触发)
│   ├── 工作台统计 (聚合订单数据)
│   └── 避雷针 (匿名备注 + 地址匹配)
└── 安全机制: 
    ├── 保证金托管 (金融账户)
    └── 保险管理 (保险公司API)
```

**数据隔离**：使用租户ID (tenant_id) 隔离不同租户数据

### 2. 订单系统模块

**需求分析**：
- 5种订单类型（铲屎、喂猫、陪玩、托管、医疗）
- 资金托管机制
- 全程录像上传
- AI 巡检报告

**技术方案**：
```
新增模块: ygm-order

├── 订单状态机:
│   PENDING → ACCEPTED → IN_SERVICE → COMPLETED
│   ↓
│   CANCELLED
│   ↓
│   DISPUTED
│
├── 资金管理:
│   ├── 托管账户 (虚拟账户)
│   ├── 结算延迟 (7天维权期)
│   └── 分账处理 (平台佣金计算)
│
└── AI 集成:
    ├── 视频上传至对象存储
    ├── 异步触发 AI 分析
    └── 生成巡检报告 (时间轴 + 异常预警)
```

### 3. 社交系统模块

**需求分析**：
- 动态发布（图文/短视频）
- 点赞/评论/关注
- 话题挑战
- "蹭蹭"/"猫亲家"关系

**技术方案**：
```
新增模块: ygm-social

├── 内容管理:
│   ├── 图文动态 (常规存储)
│   ├── 短视频 (转码 + CDN分发)
│   └── 内容风控（机审为主，可异步回调更新状态）
│
├── 互动机制:
│   ├── 点赞计数 (Redis计数器)
│   ├── 评论树结构 (支持回复)
│   └── 关注关系 (双向关注)
│
└── 社交图谱:
    ├── 猫咪关系 (猫亲家图)
    └── 推荐算法 (协同过滤)
```

**内容风控**：
- 机审：违规词、图片鉴黄等自动策略
- 争议样本可走异步策略或外部合规服务（不在本 API 仓实现工作台）

### 4. AI 功能模块

**需求分析**：
- 猫咪评分（颜值/可爱度/健康度/活跃度）
- 声音翻译器
- 症状自查
- 排行榜

**技术方案**：
```
新增模块: ygm-ai

├── 视觉识别:
│   ├── 模型加载 (PyTorch/ONNX 运行时)
│   ├── 图片评分 (单图 + 对比模式)
│   └── 批量处理 (异步队列)
│
├── 音频分析:
│   ├── 声纹特征提取
│   ├── 情感识别
│   └── 趣味生成 (模板化)
│
└── 问答系统:
    ├── RAG架构 (向量数据库 + LLM)
    ├── 知识库（可由外部维护或静态版本）
    └── 医院对接 (紧急推送)
```

**模型部署**：
- 推理服务：独立的 Python FastAPI 服务
- Java 模块通过 Dubbo 调用
- 支持多模型版本 (A/B测试)

### 5. 公益系统模块

**需求分析**：
- 投喂点地图
- TNR 众包捐赠
- 热力图展示
- 公益粮仓

**技术方案**：
```
新增模块: ygm-welfare

├── 地理信息:
│   ├── 投喂点 (经纬度 + 标记)
│   ├── LBS 查询 (GeoHash 索引)
│   └── 热力图 (聚合统计)
│
├── 众筹机制:
│   ├── 积分捐赠 (用户积分系统)
│   ├── 现金捐赠 (平台托管)
│   └── 券分发 (合作医院核销)
│
└── 自动触发:
    └── 公益粮仓 (商城订单 → 自动扣减库存)
```

### 6. 商城系统模块

**需求分析**：
- 商品分类树
- SKU 管理
- 购物车
- 订阅制
- 社区团购

**技术方案**：
```
新增模块: ygm-mall

├── 商品管理:
│   ├── SKU 系统 (库存隔离)
│   ├── 分类树形 (递归查询优化)
│   └── 价格策略 (订阅折扣)
│
├── 交易流程:
│   ├── 购物车 (Redis存储)
│   ├── 订单创建 (分布式锁)
│   └── 库存扣减 (最终一致性)
│
└── 活动与订阅:
    ├── 限时团购 (活动引擎)
    └── 订阅计划 (定时任务)
```

## 安全设计

### 数据加密

- **传输加密**：AES + RSA 双重加密（API 文档规范）
- **存储加密**：敏感字段 (身份证号、门锁密码) 加密存储
- **密钥管理**：定期轮换 RSA 密钥对

### 访问控制

- **Sa-Token**：会话管理 + 权限控制
- **多租户**：数据隔离 + 独立配置
- **接口鉴权**：`@SaCheckPermission` 注解驱动

### 数据安全

- **录像存储**：7天自动过期，加密存储
- **位置隐私**：仅订单时段共享，服务结束清除
- **匿名评价**：支持匿名，保护双方隐私

## 性能优化

### 缓存策略

| 数据类型 | 缓存层 | 过期时间 |
|----------|----------|----------|
| 用户会话 | Redis | 7天 |
| 热点内容 | Redis | 1小时 |
| 排行榜 | Redis | 1天 |
| 配置数据 | 本地缓存 | 永久(定期刷新) |

### 数据库优化

- **分页查询**：MyBatis-Plus PageHelper
- **索引策略**：
  - 订单表：(order_no, mjs_id, status)
  - 动态表：(user_id, create_time)
  - 地理查询：(longitude, latitude) 空间索引
- **读写分离**：主库写，从库读

### 消息队列

| 场景 | 队列技术 | 用途 |
|------|----------|------|
| AI 评分请求 | RabbitMQ | 削峰填谷 |
| 订单状态变更 | RabbitMQ | 异步通知 |
| 公益粮仓扣减 | RabbitMQ | 最终一致性 |
| 推送通知 | RabbitMQ | 延迟发送 |

## 部署架构

```
[Internet]
    ↓
[Nginx 负载均衡]
    ↓
[Spring Cloud Gateway:8080]
    ├─→ 用户扩展 (ygm-users-service 等，端口见各模块 application.yml)
    ├─→ ygm-mjs (9202)
    ├─→ ygm-order (9205)
    ├─→ ygm-pay (9210)  ← 微信/支付宝预下单与异步通知
    ├─→ ygm-social (9203)
    └─→ ygm-ai (9200)
    ↓
[Redis Cluster]
    ↓
[MySQL 主从集群]
    ↓
[Elasticsearch Cluster]
    ↓
[OSS 文件存储]
```

端口以仓库内 `ygm-modules/*/application.yml` 为准；勿与 `ygm-resource` 等服务复用同一端口。

### 部署环境变量（第三方 AI，勿提交密钥）

| 变量 | 用途 | 配置位置示例 |
|------|------|----------------|
| `DASHSCOPE_API_KEY` | 阿里云 DashScope API Key；写入 **`spring.ai.dashscope.api-key`**（Spring AI Alibaba），Starter 提供 `ChatModel` / `ImageModel` 后自动走多模态评分与文生图报告 | 密钥管理 / 容器环境 |
| （可选）模型与文生图参数 | 在 Nacos `ygm-ai.yml` 中配置 **`spring.ai.dashscope.chat.options.model`**、**`spring.ai.dashscope.image.options.*`**（`model` / `n` / `style` / `size` 等），与 Spring AI 文档一致 | Nacos |
| （供应商自定） | 其它鉴权或代理相关变量通过占位符读取，**不入库、不进 Git** | 密钥管理 / CI Secret |

未配置有效 DashScope 密钥或 Starter 未创建 `ChatModel` 时，评分接口使用 URL 哈希演示分；报告图在无 `ImageModel` 或文生图失败时回退占位链接。接入百炼时需配置 `spring.ai.dashscope.api-key`，且猫咪图片 `photoUrl` 须公网可访问。

### 部署与配置（微信支付 / 支付宝，勿提交私钥）

| 配置项 | 用途 | 配置位置 |
|--------|------|-----------|
| `ygm.pay.alipayNotifyUrl` / `ygm.pay.wechatNotifyUrl` | 异步通知 URL，须公网经网关可达 | Nacos `ygm-pay.yml` |
| `ygm.pay.alipay.*` | `appId`、`privateKey`、`alipayPublicKey`（RSA2） | Nacos `ygm-pay.yml` |
| `ygm.pay.wechat.enabled` | `true` 时注册微信 SDK 配置并拉取平台证书 | Nacos `ygm-pay.yml` |
| `ygm.pay.wechat.*` | `mchId`、`mchSerialNo`、`apiV3Key`、`appId`、`privateKeyPath` 或 `privateKeyPem` | Nacos `ygm-pay.yml` |

订单预下单：`POST /order/{id}/pay/prepay`（Dubbo → `ygm-pay`）；回调：`/pay/notify/alipay`、`/pay/notify/wechat`（验签后 Dubbo 回写 `ygm_order`）。表 `ygm_pay_record` 见 `script/sql/update/alter_ygm_pay_record.sql`。

## 调研结论

1. **技术可行性**：现有 ygm 框架完全支持约个喵所需功能
2. **架构扩展**：新增 6 个业务模块，保持微服务独立性
3. **AI 集成**：采用独立推理服务 + Dubbo 调用模式
4. **安全合规**：满足支付、实名认证、数据加密等要求
5. **性能容量**：设计支持 10k 并发、100k 日订单

**下一步**：进入 Phase 1 设计阶段，输出详细的数据模型和 API 契约。
