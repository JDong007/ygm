# Data Model: 003 平台后续能力

**Feature**: 003-follow-on-capabilities  
**Date**: 2026-04-18

**权威来源**: `001` 全量 DDL 见 `../001-cat-care-platform/contracts/sql-schema.sql`；本特性 **增量** 见同目录 `contracts/sql-schema-follow-on.sql`。

## 增量 DDL 执行顺序（仓库脚本）

与 `001` 主 DDL 对齐时：**先**应用核心库增量（`script/sql/update/update_cat_care_ygm_core.sql` 与 specs 中 `sql-schema.sql` 由 `check_cat_care_contracts.sh` 校验一致），**再**按需执行 003 相关文件（可重复执行前请确认脚本是否幂等）：

| 顺序 | 文件 | 说明 |
|------|------|------|
| 1 | `script/sql/update/update_003_follow_on_capabilities.sql` | 003 主增量：`ygm_order_dispute`、寻猫候选、`ygm_tnr_*` 等 |
| 2 | `script/sql/update/alter_ygm_sys_config_ai_assistant.sql` | 猫咪助手日上限等（若使用 `SysConfigRow` 读配置） |
| 3 | `script/sql/update/alter_ygm_mall_group_buy_logistics.sql` | 商城团购截止 + 订单物流字段（US5） |

其他约个喵增量（如 `update_cat_care_social.sql`、`alter_ygm_order_address_info.sql` 等）按发布说明单独执行，**不**并入本表。

## 实体与表映射

### 诉求（Case / Dispute）

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| 订单诉求 | `ygm_order_dispute` | 绑定 `ygm_order.id`，记录类型、发起人、阶段、结论摘要、退款意向引用 |
| 可选：流转记录 | `ygm_order_dispute_event` | 阶段变更、双方可见的补充说明（避免把完整聊天记录塞进主表） |

**状态（示例）**: `submitted` → `in_review` → `awaiting_counterparty` → `resolved` / `rejected` / `withdrawn`。实现时用 `TINYINT` + `COMMENT` 枚举，与接口文档一致。

### 寻猫启示与线索

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| LostCatNotice | `ygm_lost_cat` | 已存在于 001 |
| LostCatTip | `ygm_lost_cat_clue` | 已存在于 001 |
| 候选匹配 | `ygm_lost_cat_match_candidate` | 003 增量；关联启示与线索、算法分、人审状态 |

### 猫咪助手

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| AssistantSession | `ygm_ai_session` | 已存在 |
| 消息 | `ygm_ai_message` | 已存在；`visit_level` 用于就医引导分级 |

### 地图点位与 TNR 意向

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| MapPoint | `ygm_feeding_point` | 已存在；可按 `urgency_level`、地理索引查询 |
| TnrIntent / 活动报名 | `ygm_tnr_activity`, `ygm_tnr_signup` | 003 增量（与 `ygm_tnr_donation` 并存） |

### 商品与购物订单

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| Product/SKU/Cart/Order | `ygm_mall_product`, `ygm_mall_sku`, `ygm_mall_cart`, `ygm_mall_order`, `ygm_mall_order_item`, `ygm_mall_subscription` | 已存在于 001 |

### 服务摘要（喵星云）

| Spec 概念 | 物理表 | 说明 |
|-----------|--------|------|
| ServiceInsight | `ygm_ai_report` | 已存在；与 `ygm_order_video` 协同 |
| 录像片段 | `ygm_order_video` | `ai_processed` 驱动异步流水线 |

## 关系概览

- `ygm_order` 1 — 0..1 `ygm_order_dispute`（同一订单可限制同时仅一条进行中的诉求，业务规则层约束）  
- `ygm_lost_cat` 1 — n `ygm_lost_cat_clue`；`ygm_lost_cat_match_candidate` n — 1 启示、可选关联线索  
- `ygm_ai_session` 1 — n `ygm_ai_message`  
- `ygm_order` 1 — n `ygm_order_video`；1 — 0..1 `ygm_ai_report`  
- `ygm_mall_order` 独立于 `ygm_order`（服务单与零售单分表）

## 验证规则（摘录）

- 诉求：仅 **订单参与方或平台** 可读详细内容；阶段迁移需记录时间戳与操作者类型（用户/系统/运营）。  
- 退款展示：`ygm_order_dispute` 中记录的同意退款金额须 **≤** 订单可退上限（与支付模块规则一致）。  
- 寻猫匹配：只有发布者可对候选执行「确认疑似 / 排除」；不得将候选直接写死为「已找回」。  
- 助手：急性症状类问题答案必须带 **就医优先** 表述且不得含药品剂量。  
