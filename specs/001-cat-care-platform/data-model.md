# Data Model: 约个喵数据模型设计

**Feature**: 001-cat-care-platform  
**Date**: 2026-04-10

## 概述

本文档定义约个喵平台的核心数据模型，涵盖用户、喵洁士、订单、社交、AI、商城、公益等域的实体关系。

**与实现一致**：物理表名、字段类型与索引以 `contracts/sql-schema.sql` 为准。**业务表统一 `ygm_*` 前缀**，与仓库/服务名（`ygm-user`、`ygm-order` 等）一致，便于识别「约个喵 / ygm 业务库」对象；`mj` 等缩写对外含义不清，已弃用为表前缀。用户域使用 `ygm_user` / `ygm_user_address` / `ygm_user_auth`，**不使用 `sys_*` 表名**，以免与通用「管理类用户表」概念混淆。列名中的 `mjs_no`、`mjs_id`、配置键 `mjs_*` 等保留为**喵洁士 / 配置语义**缩写，与表前缀无关。

## 核心实体关系图

```
┌─────────────┐
│   User     │ (用户)
│ (用户表)   │
└──────┬──────┘
       │
       ├──────────────────┬──────────────────┬──────────────┐
       │                │                  │              │
       ▼                ▼                  ▼              ▼
┌─────────────┐  ┌──────────────┐  ┌──────────┐  ┌──────────┐
│ CatProfile  │  │    Order     │  │ Moment   │  │ Product  │
│ (猫咪档案) │  │  (订单)     │  │ (动态)   │  │ (商品)  │
└─────────────┘  └──────────────┘  └──────────┘  └──────────┘
       │                │              │              │
       │                │              │              │
       │                │              │              ▼
       │                │              │        ┌──────────┐
       │                │              ▼        │  Cart     │
       │                │      ┌──────────┐  │ (购物车)  │
       │                │      │ Review   │  └──────────┘
       │                │      │ (评价)   │
       │                └──────┘          │
       │                │                  │
       │                │                  │
       ▼                │                  │
┌─────────────┐  │                  │
│  MjsProfile  │  │                  │
│ (喵洁士资料) │  │                  │
└──────┬──────┘  │                  │
       │           │                  │
       │           │                  │
       ▼           │                  │
┌─────────────┐  │                  │
│ ServiceNote │  │                  │
│ (服务备注)  │  │                  │
└─────────────┘  │                  │
                  │                  │
                  │                  │
                  ▼                  ▼
           ┌──────────────────────────┐
           │    Welfare            │
           │  (公益系统)           │
           └──────────────────────────┘
                      │
                      ▼
              ┌─────────────┐
              │FeedingPoint │
              │ (投喂点)    │
              └─────────────┘
```

## 实体定义

### 用户域 (User Domain)

#### ygm_user (用户主表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 用户主键 | PK |
| user_no | varchar(32) | 业务用户编号 | UK |
| username | varchar(64) | 登录名 | UK |
| password | varchar(128) | 密码（BCrypt） | |
| phone | varchar(20) | 手机号 | UK |
| nickname | varchar(64) | 昵称 | |
| email | varchar(128) | 邮箱 | |
| user_type | tinyint | 1铲屎官 2喵洁士 3双重 | IDX |
| status | tinyint | 0禁用 1正常 2黑名单 | IDX |
| tenant_id | varchar(16) | 租户 | IDX |
| point_balance | int | 积分 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_user_address (用户地址表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 用户ID | IDX |
| contact_name | varchar(32) | 联系人 | |
| contact_phone | varchar(20) | 联系电话 | |
| province / city / district | varchar(32) | 省市区 | |
| address | varchar(256) | 详细地址 | |
| longitude / latitude | decimal(10,6) | 坐标 | IDX |
| house_type | tinyint | 房屋类型 | |
| door_pwd | varchar(256) | 门锁密码（AES） | |
| has_pet / pet_count | tinyint | 宠物信息 | |
| is_default | tinyint | 是否默认 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_user_auth (实名认证表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 用户ID | UK |
| real_name | varchar(32) | 真实姓名 | |
| id_card | varchar(256) | 证件号（AES） | |
| id_card_front / id_card_back / face_photo | varchar(512) | 影像材料 | |
| face_pass / no_crime_status / auth_status | tinyint | 各阶段状态 | IDX |
| auth_time | datetime | 通过时间 | |
| created_at / updated_at | datetime | 时间戳 | |

### 喵洁士域 (Cat Sitter Domain)

#### ygm_cleaner_profile (喵洁士资料表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 喵洁士主键 | PK |
| user_id | bigint | 关联用户ID | IDX |
| mjs_no | varchar(32) | 喵洁士业务编号 | UK |
| service_years | int | 养猫年限 | |
| cat_types | varchar(50) | 擅长猫咪类型(逗号分隔) | |
| has_first_aid | tinyint | 是否有急救证书 | |
| intro | text | 个人简介 | |
| level / level_name | tinyint, varchar | 等级与展示名 | IDX |
| total_orders / completed_orders | int | 接单统计 | IDX |
| rating / good_rate / repurchase_rate | decimal | 评分与比率 | |
| deposit_* / insurance_* / apply_status / status | tinyint、decimal | 保证金、保险、入驻与在线状态 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

**等级门槛**：可读 `ygm_sys_config` 中 `mjs_level_thresholds`（JSON）；逻辑分级如下（非独立物理表时以此为准）。

**等级定义**：
| level | name | threshold | benefits |
|-------|------|-----------|---------|
| 1 | 新手喵洁士 | 0 | 基础接单 |
| 2 | 初级喵洁士 | 10 | 优先推荐 |
| 3 | 中级喵洁士 | 30 | 高额意外险 |
| 4 | 高级喵洁士 | 60 | 高阶服务权益 |
| 5 | 金牌喵洁士 | 100 | 定制工服 |
| 6 | 铂金喵洁士 | 150 | 线下培训认证 |

#### ygm_service_note (服务备注 / 避雷针)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| cleaner_id | bigint | 填写者（喵洁士） | IDX |
| address_id | bigint | 关联地址 | IDX |
| note_type | tinyint | 1猫咪特性 2环境 3风险 | |
| content | varchar(512) | 备注正文 | |
| is_anonymous | tinyint | 是否匿名 | |
| created_at | datetime | 创建时间 | |

#### ygm_cleaner_schedule (排班)

按「星期 + 时间段」建模；完整列见 `contracts/sql-schema.sql`。

### 订单域 (Order Domain)

#### ygm_order (服务订单表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 订单ID | PK |
| order_no | varchar(32) | 订单号 | IDX |
| user_id | bigint | 铲屎官ID | IDX |
| mjs_id | bigint | 接单喵洁士 profile.id | IDX |
| address_id | bigint | 服务地址ID | |
| order_type | tinyint | 订单类型 1铲屎 2喂猫 3陪玩 4综合托管 5医疗陪护 | IDX |
| status | tinyint | 订单状态（与 SQL 注释：0待分配…5已取消 对齐） | IDX |
| service_start_time | datetime | 服务开始时间 | |
| service_end_time | datetime | 服务结束时间 | |
| service_duration | int | 服务时长(分钟) | |
| service_days | int | 服务天数 | |
| cat_count | int | 猫咪数量 | |
| cat_info | json | 猫咪信息JSON | |
| pay_amount / pay_status | decimal, tinyint | 实付与支付状态 | |
| platform_commission / cleaner_income | decimal | 佣金与喵洁士实得 | |
| settle_status | tinyint | 结算状态 | IDX |
| emergency_contact_id | bigint | 紧急联系人ID | |
| special_requirements | varchar(500) | 特殊要求备注 | |
| cancel_reason | varchar(200) | 取消原因 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | IDX |

#### ygm_pay_record (支付流水表)

支付服务预下单落库及渠道回调幂等；DDL 见 `script/sql/update/alter_ygm_pay_record.sql`（若与 `contracts/sql-schema.sql` 尚未合并，以增量脚本为准）。

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id / order_no | bigint, varchar | 关联订单 | IDX |
| out_trade_no | varchar(128) | 商户侧支付单号（渠道 out_trade_no） | UK |
| pay_channel | tinyint | 1微信 2支付宝 | |
| amount | decimal(10,2) | 金额（元） | |
| status | tinyint | 0待支付 1成功 2关闭 | |
| third_trade_no | varchar(128) | 渠道交易号 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_order_record (订单服务记录表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id | bigint | 订单ID | IDX |
| record_type | tinyint | 1到达…7离开 | IDX |
| content | varchar(512) | 描述 | |
| photos | json | 多图 URL | |
| longitude / latitude | decimal(10,6) | 打卡坐标 | |
| is_abnormal / abnormal_type | tinyint | 异常标记 | |
| created_at | datetime | 创建时间 | |

#### ygm_order_video (服务录像表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id | bigint | 订单ID | IDX |
| video_url | varchar(512) | 视频 URL | |
| start_time / end_time | datetime | 片段时间 | |
| duration | int | 秒 | |
| file_size | bigint | 字节 | |
| expire_at | datetime | 过期时间 | |
| ai_processed | tinyint | 视频侧 AI 处理状态 | |
| created_at | datetime | 创建时间 | |

#### ygm_ai_report (AI巡检报告表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id | bigint | 订单ID | UK |
| generate_time | datetime | 报告生成时间 | |
| highlight_moments / abnormal_alerts | json | 高光与告警 | |
| feeding_times / water_times / litter_times / play_duration | 数值 | 服务摘要指标 | |
| cat_mood | varchar(16) | 情绪摘要 | |
| created_at | datetime | 创建时间 | |

### 社交域 (Social Domain)

#### ygm_moment (动态表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 发布者 | IDX |
| content | text | 文字 | |
| content_type | tinyint | 1图文 2视频 | IDX |
| media_urls | json | 媒体 URL 列表 | |
| topic_id / cat_id | bigint | 话题、关联猫 | IDX |
| location / longitude / latitude | varchar, decimal | 位置 | IDX |
| like_count / comment_count / collect_count / view_count | int | 计数 | |
| content_level | tinyint | 1普通 2优质 3官方推荐 | IDX |
| audit_status | tinyint | 0待审 1通过 2拒绝 | IDX |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | IDX |

#### ygm_topic (话题表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| topic_name | varchar(50) | 话题名 | |
| topic_icon / description | varchar | 图标与描述 | |
| is_hot | tinyint | 是否热门 | IDX |
| post_count | int | 参与数 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_like (点赞表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 点赞用户 | IDX |
| target_type | tinyint | 1动态 2评论 3猫咪 | IDX |
| target_id | bigint | 目标 ID | IDX |
| created_at | datetime | 创建时间 | |

**复合唯一索引**: (user_id, target_type, target_id)

#### ygm_comment (评论表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| moment_id | bigint | 动态 ID | IDX |
| user_id | bigint | 评论者 | IDX |
| parent_id | bigint | 父评论 | IDX |
| reply_to_user_id | bigint | @ 对象用户 | |
| content | varchar(500) | 正文 | |
| created_at | datetime | 创建时间 | |

#### ygm_follow (关注表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 关注者 | IDX |
| follow_type | tinyint | 1用户 2猫咪 | IDX |
| target_id | bigint | 被关注对象 ID | IDX |
| created_at | datetime | 创建时间 | |

**复合唯一索引**: (user_id, follow_type, target_id)

#### ygm_voice_analysis (声音翻译记录)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id / cat_id | bigint | 用户、猫 | IDX |
| voice_url | varchar(512) | 音频 URL | |
| analysis_result / confidence / emotion_tag | varchar | AI 文案与标签 | |
| share_card_url | varchar(512) | 分享卡片图 | |
| created_at | datetime | 创建时间 | |

### 猫咪档案域 (Cat Profile Domain)

#### ygm_cat_profile (猫咪档案表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| cat_no | varchar(32) | 业务编号 | UK |
| user_id | bigint | 主人 | IDX |
| cat_name | varchar(64) | 名字 | IDX |
| avatar / breed / birthday / gender | — | 基础信息 | |
| weight / color | decimal, varchar | 体重、毛色 | |
| character_tags | json | 性格标签 | |
| is_neutered / neuter_date | tinyint, date | 绝育 | |
| health_status | tinyint | 1健康 2亚健康 3生病 | IDX |
| medical_history / diet_habits / emergency_notes | text, varchar | 健康与习惯 | |
| card_style / is_public | tinyint | 名片与公开 | IDX |
| view_count / rub_count | int | 曝光与互动 | |
| relative_cat_id | bigint | 猫亲家快捷关联（可选） | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_cat_vaccine (疫苗记录表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| cat_id | bigint | 猫咪 | IDX |
| vaccine_name / vaccine_date / next_date | varchar, date | 疫苗与日期 | IDX |
| hospital | varchar(128) | 接种点 | |
| remind_sent | tinyint | 是否已提醒 | |
| created_at | datetime | 创建时间 | |

#### ygm_cat_relative (猫亲家关系表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| cat_id / target_cat_id | bigint | 双方猫咪 | UK 组合 |
| status | tinyint | 0待确认 1已接受 2已拒绝 | |
| created_at / updated_at | datetime | 时间戳 | |

**复合唯一索引**: (cat_id, target_cat_id)

### 寻猫域 (Lost Cat Domain)

#### ygm_lost_cat (寻猫启示)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 发布者 | IDX |
| title / description | varchar, text | 标题与详情 | |
| photos | json | 图集 | |
| longitude / latitude | decimal(10,6) | 坐标 | IDX |
| reward_amount | decimal(10,2) | 悬赏 | |
| status | tinyint | 0寻找中 1已找回 2已放弃 | IDX |
| winner_clue_id | bigint | 获奖线索 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_lost_cat_clue (寻猫线索)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| lost_cat_id | bigint | 启示 ID | IDX |
| user_id | bigint | 线索提供者 | |
| content | varchar(512) | 线索描述 | |
| photos | json | 附图 | |
| reward_paid | tinyint | 悬赏是否发放 | |
| status | tinyint | 0待确认 1有效 2无效 | |
| created_at | datetime | 创建时间 | |

### AI 域 (AI Domain)

#### ygm_ai_score (猫咪评分记录)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id / cat_id | bigint | 用户、猫 | IDX |
| photo_url | varchar(512) | 待评图片 | |
| appearance_score … activity_score / overall_score | tinyint | 各维度与综合分 | |
| breed_rank_hint | varchar(64) | 品种内排名提示 | |
| report_card_url / compare_result | varchar | 报告图、对比文案 | |
| created_at | datetime | 创建时间 | |

> 周榜/月榜等排行若需落库，可在后续版本增加独立表或由缓存 + 定时任务实现；当前合约以 `ygm_ai_score` 为主。

#### ygm_ai_session (AI 咨询会话)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | varchar(64) | 会话 ID（PK） | PK |
| user_id / cat_id | bigint | 用户、关联猫 | IDX |
| consult_type | tinyint | 1问答 2症状 3饮食 4选品 5紧急 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_ai_message (AI 咨询消息)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| session_id | varchar(64) | 会话 | IDX |
| role | tinyint | 1用户 2AI | |
| content | text | 消息正文 | |
| visit_level | tinyint | 就医建议等级 | |
| related_hospital_id | bigint | 关联医院 | |
| related_product_ids | json | 关联商品 ID | |
| created_at | datetime | 创建时间 | |

### 商城域 (Mall Domain)

#### ygm_mall_category (商品分类)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| parent_id | bigint | 父分类 | IDX |
| category_name / category_icon | varchar | 名称与图标 | |
| sort_order | int | 排序 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_mall_product (商品表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| category_id | bigint | 分类 | IDX |
| product_name / product_desc / main_image | varchar, text | 名称、描述、主图 | IDX |
| merchant_type | tinyint | 1自营 2POP | |
| is_subscription / subscription_discount | tinyint, decimal | 订阅与折扣 | |
| is_group_buy | tinyint | 是否团购 | |
| sale_price / stock / sales_count | decimal, int | 展示价与库存销量 | |
| is_hot / status | tinyint | 热门与上下架 | IDX |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_mall_sku (SKU 表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| product_id | bigint | 商品 | IDX |
| sku_name | varchar(50) | SKU 名 | |
| sale_price / cost_price / stock | decimal, int | 价格与库存 | |
| sku_attrs | json | 规格属性 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_mall_cart (购物车)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id / sku_id | bigint | 用户与 SKU | UK 组合 |
| quantity / is_selected | int, tinyint | 数量与勾选 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_mall_order (商城订单)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 买家 | IDX |
| order_no | varchar(32) | 订单号 | UK |
| order_type | tinyint | 1普通 2团购 3订阅 | |
| total_amount / charity_amount | decimal | 总额与公益捐赠 | |
| status / pay_status | tinyint | 订单与支付状态 | IDX |
| address_id | bigint | 收货地址 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_mall_order_item (订单明细 · 快照)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id | bigint | 订单 | IDX |
| sku_id | bigint | SKU | |
| product_name / sku_name / main_image | varchar | 下单快照 | |
| unit_price / quantity / subtotal | decimal, smallint | 单价、件数、小计 | |

#### ygm_mall_subscription (订阅计划)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id / sku_id | bigint | 用户与 SKU | IDX |
| cycle_type | tinyint | 1周 2月 | |
| next_ship_date | date | 下次发货 | |
| status | tinyint | 0暂停 1有效 | |
| created_at / updated_at | datetime | 时间戳 | |

### 公益域 (Welfare Domain)

#### ygm_hospital (合作医院)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| name / address / phone | varchar | 名称、地址、电话 | |
| longitude / latitude | decimal(10,6) | 坐标 | IDX |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_feeding_point (投喂点)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 上报人 | IDX |
| location_name / address | varchar | 位置描述 | |
| longitude / latitude | decimal(10,6) | 坐标 | IDX |
| service_radius | int | 服务半径(米) | |
| photos | json | 现场照片 | |
| cat_count / is_neutered | int, tinyint | 猫数量、绝育情况 | |
| urgency_level | tinyint | 1一般 2较急 3紧急 | IDX |
| heat_value | int | 热力值 | IDX |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_tnr_donation (TNR 捐赠记录)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 捐赠人 | IDX |
| donation_type | tinyint | 1积分 2现金 | IDX |
| points_amount / cash_amount | int, decimal | 数额 | |
| target_point_id | bigint | 投喂点 | IDX |
| coupon_type | tinyint | 券类型 | |
| status | tinyint | 0待核销 1已核销 | IDX |
| hospital_id | bigint | 合作医院 | |
| created_at | datetime | 创建时间 | |

### 领养域 (Adoption Domain)

#### ygm_adoption (送养信息表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 送养人 | IDX |
| cat_name / breed | varchar | 名称与品种 | IDX |
| age_month / gender / health_status / neuter_status | smallint, tinyint | 基本情况 | |
| photos / description | json, text | 图集与说明 | |
| adoption_requirements | varchar(500) | 领养条件 | |
| reward_amount | decimal(10,2) | 悬赏 | |
| status | tinyint | 1待领养 2已领养 3下架 | IDX |
| audit_status | tinyint | 0待审 1通过 2拒绝 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

#### ygm_adoption_apply (领养申请)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| adoption_id | bigint | 送养单 | IDX |
| applicant_user_id | bigint | 申请人 | IDX |
| housing_type / has_screen_windows | tinyint | 住宅与纱窗 | |
| home_visit_video | varchar(512) | 家访视频 URL | |
| extra_info | json | 扩展问卷 | |
| status | tinyint | 0待审 1通过 2拒绝 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_adoption_followup (领养回访)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| adoption_id | bigint | 送养单 | IDX |
| apply_id | bigint | 关联申请（可选） | |
| followup_day | smallint | 如 30/90/180 | |
| due_date | date | 应回访日 | IDX |
| remind_sent | tinyint | 是否已提醒 | |
| content | text | 回访记录 | |
| completed_at / created_at | datetime | 完成时间、创建时间 | |

### 评价域 (Evaluation Domain)

#### ygm_evaluation (服务订单评价表)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| order_id | bigint | 服务订单 ID | IDX |
| evaluator_id / evaluatee_id | bigint | 评价者、被评价者 | IDX |
| evaluator_type | tinyint | 1铲屎官评喵洁士 2反向 | IDX |
| service_quality … friendliness | tinyint | 各维度 1–5（按方向选用） | |
| overall_rating | decimal(2,1) | 综合分 | IDX |
| content / tags / photos | text, json | 文字与多媒体 | |
| is_anonymous | tinyint | 是否匿名 | |
| reply_content / reply_time | text, datetime | 被评价方回复 | |
| appeal_reason / appeal_status | text, tinyint | 申诉 | |
| created_at / updated_at / deleted_at | datetime | 时间戳与软删 | |

**复合唯一索引**: (order_id, evaluator_type)

### 消息与配置 (Notification & Config)

#### ygm_notification (通知)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 接收用户 | IDX |
| type | tinyint | 1系统 2订单 3社交 4活动 5公益 | |
| title / body | varchar | 标题与摘要 | |
| source_type / source_id | varchar, bigint | 多态来源 | IDX |
| extra | json | 扩展跳转参数 | |
| is_read | tinyint | 是否已读 | IDX |
| created_at | datetime | 创建时间 | |

**联合索引**: (user_id, is_read)

#### ygm_push_setting (推送开关)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| user_id | bigint | 用户 | UK |
| order_notify / social_notify / marketing_notify | tinyint | 各类开关 | |
| created_at / updated_at | datetime | 时间戳 | |

#### ygm_sys_config (业务配置键值)

| 字段名 | 类型 | 描述 | 索引 |
|---------|------|------|------|
| id | bigint | 主键 | PK |
| config_key | varchar(64) | 键 | UK |
| config_value | text | 值 | |
| description | varchar(256) | 说明 | |
| created_at / updated_at | datetime | 时间戳 | |

## 数据库设计原则

### 命名规范

- 表名: 统一 `ygm_` 前缀 + 实体名，如 `ygm_order`, `ygm_moment`（见 `contracts/sql-schema.sql`）
- 字段名: snake_case；时间字段多为 `created_at` / `updated_at` / `deleted_at`
- 主键: 多数表为自增 `id`（BIGINT）；业务展示编号用 `user_no`、`order_no`、`cat_no`、`mjs_no` 等
- 外键: `{reference}_id`，如 `user_id`, `cleaner_id`, `order_id`

### 索引策略

- 单列索引: 高频查询字段
- 复合索引: 多条件查询
- 联合索引: 关联查询优化
- 时间索引: 范围查询优化

### 分表策略

| 表 | 分表策略 | 分表字段 |
|---|----------|----------|
| ygm_moment | 按月分表 | `created_at`（与 `contracts/sql-schema.sql` 列名一致） |
| ygm_comment | 按月分表 | `created_at` |
| ygm_ai_score | 按用户ID哈希分表 | user_id |
| ygm_order | 按年分表 | `created_at` |

### 数据迁移

```sql
-- 增量脚本建议目录: script/sql/update/（MySQL）
-- 命名示例: update_cat_care_ygm_core.sql
```

## 数据字典

### 订单状态 (Order Status) — `ygm_order.status`

| 状态码 | 状态名称 | 说明 |
|---------|---------|------|
| 0 | 待分配 | 已下单，待匹配喵洁士 |
| 1 | 待服务 | 已分配/接单，待上门 |
| 2 | 服务中 | 服务进行中 |
| 3 | 待确认 | 待用户确认完成 |
| 4 | 已完成 | 服务结束 |
| 5 | 已取消 | 订单取消 |

### 实名认证状态 (Auth Status) — `ygm_user_auth.auth_status`

| 状态码 | 状态名称 | 说明 |
|---------|---------|------|
| 0 | 待审核 | 已提交资料 |
| 1 | 审核中 | 处理中 |
| 2 | 已通过 | 认证成功 |
| 3 | 已拒绝 | 未通过 |

### 喵洁士等级 (MJS Level)

| 等级 | 名称 | 订单数 | 权益 |
|-----|------|-------|-----|
| 1 | 新手喵洁士 | 0 | 基础接单 |
| 2 | 初级喵洁士 | 10+ | 优先推荐 |
| 3 | 中级喵洁士 | 30+ | 高额意外险 |
| 4 | 高级喵洁士 | 60+ | 高阶服务权益 |
| 5 | 金牌喵洁士 | 100+ | 定制工服 |
| 6 | 铂金喵洁士 | 150+ | 线下培训认证 |

### 内容类型 (Content Type)

| 类型 | 名称 | 说明 |
|-----|------|------|
| 1 | 图文 | 图片+文字内容 |
| 2 | 短视频 | 60秒内视频 |
| 3 | 直播 | 实时直播 |

### 目标类型 (Target Type)

| 类型 | 名称 | 说明 |
|-----|------|------|
| 1 | 动态 | 社交动态 |
| 2 | 评论 | 动态评论 |
| 3 | 猫咪档案 | 猫咪电子名片 |

### AI 就医等级 (AI Visit Level)

| 等级 | 名称 | 说明 |
|-----|------|------|
| 1 | 居家观察 | 症状轻微，可在家观察 |
| 2 | 建议就诊 | 症状需要专业诊断 |
| 3 | 立即就医 | 症状严重，需紧急处理 |

## 性能优化建议

1. **查询优化**：
   - 订单列表: 使用 `status` + `created_at` 复合索引
   - 附近喵洁士: 使用 LBS 空间索引
   - 动态列表: 使用 `content_level` + `created_at`（及分表路由键）查询

2. **缓存策略**：
   - 用户信息: Redis 缓存 30 分钟
   - 热门话题: Redis 缓存 1 小时
   - 排行榜: Redis 缓存 1 天

3. **读写分离**：
   - 查询操作路由到从库
   - 写入操作路由到主库
   - 使用 MyBatis 动态数据源配置

## 数据安全

1. **敏感字段加密**：
   - 身份证号: AES 加密存储
   - 门锁密码: AES 加密存储
   - 手机号: 部分脱敏显示

2. **数据备份**：
   - 每日全量备份
   - 实时 binlog 同步
   - 异地容灾备份

3. **数据删除**：
   - 软删除机制（`deleted_at IS NULL` 为有效记录；与 `contracts/sql-schema.sql` 中带软删字段的表一致）
   - 数据保留期: 180 天后物理删除
   - 用户数据导出: 支持个人数据导出
