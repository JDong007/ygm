# Research: 003 平台后续能力

**Feature**: 003-follow-on-capabilities  
**Date**: 2026-04-18

## 调研目标

在不动产品 spec 边界的前提下，为六条用户价值切片选定 **与现有 ygm 仓库一致** 的实现策略，并明确 **001 已有 DDL** 与 **本特性增量 DDL** 的分工。

## 关键结论

### 1. 与 001 数据模型的关系

**Decision**: 以 `specs/001-cat-care-platform/contracts/sql-schema.sql` 为基线；003 仅追加 **`contracts/sql-schema-follow-on.sql`** 中定义的缺表/缺字段。商城（`ygm_mall_*`）、寻猫（`ygm_lost_cat` / `ygm_lost_cat_clue`）、AI 会话（`ygm_ai_session` / `ygm_ai_message`）、投喂点（`ygm_feeding_point`）、喵星云（`ygm_order_video` + `ygm_ai_report`）、TNR 捐赠（`ygm_tnr_donation`）等 **已在 001 契约中存在**，实现阶段以 **补接口与业务逻辑** 为主，而非重复建表。

**Rationale**: 避免双份 schema 漂移；与 `check_cat_care_contracts` 类脚本及 `update_cat_care_ygm_core.sql` 同步策略一致。

**Alternatives considered**: 为每个故事新建独立数据库 schema — 维护成本高，否决。

### 2. 订单诉求（纠纷）数据归属

**Decision**: 新增 **`ygm_order_dispute`**（及必要的事件/留言表），挂在 **服务订单** 域，由 **`ygm-order`** 模块实现读写；退款执行与 **支付结果回写** 通过已有 **`ygm-pay`**（及 Remote 接口）完成，诉求表保存 **平台对用户可见的处理阶段与金额结论**，不重复存储渠道原始报文。

**Rationale**: 纠纷生命周期与 `ygm_order` 强绑定；资金状态仍以支付子系统为准。

**Alternatives considered**: 独立 `ygm-support` 服务 — 在目前规模下增加运维与分布式事务复杂度，可作为后续拆分点。

### 3. 寻猫「候选匹配」

**Decision**: 在 **线索与启示已存在** 的前提下，增加 **`ygm_lost_cat_match_candidate`**（启示 ID、线索 ID、分数/等级、人工确认状态）或使用 **启示表 JSON 字段** 存候选列表；首期推荐 **独立窄表**，便于按状态查询与审计。

**Rationale**: 满足 spec「发布者确认/排除」与可追溯；图像相似度计算可异步任务写入候选表。

**Alternatives considered**: 仅存于搜索引擎 — 不利于强一致与用户确认态查询。

### 4. 猫咪助手

**Decision**: 使用现有 **`ygm_ai_session` / `ygm_ai_message`**；生成侧采用 **Spring AI Alibaba**（仓库已纳入 BOM）对接大模型，**服务端** 固化 `visit_level` 与「拒绝处方/剂量」等规则（与表字段注释一致）。

**Rationale**: 与 001 建模对齐；便于审计消息级 `visit_level`。

**Alternatives considered**: 仅存前端调用第三方 — 无法满足会话持久化与抽检验收。

### 5. 地图与 TNR 意向

**Decision**: **浏览/上报** 使用 **`ygm_feeding_point`**；**TNR 活动报名** 在基线缺少独立「活动/报名」表时，由 **follow-on DDL** 增加 `ygm_tnr_activity`、`ygm_tnr_signup`（或等价命名），与 `ygm_tnr_donation` 区分：捐赠记录用钱/积分，**报名** 用参与状态。

**Rationale**: 满足 spec「意向与进度可见」；捐赠表不足以表达报名流程。

**Alternatives considered**: 用通知表代替报名 — 无法用结构化方式做「我的报名」列表。

### 6. 商城闭环

**Decision**: 以 **`ygm_mall_*`** 表为单一天线来源；下单与 **复用 001/已实现** 的支付模块对 **商城订单号** 做预支付与回调，与 **服务订单** 分单种展示。

**Rationale**: spec 要求「至少一种售卖形态一期可用」；表中已有 `is_group_buy` / `is_subscription` 等布尔位。

**Alternatives considered**: 与服务订单共用一张表 — 领域混杂，不利于售后与统计。

### 7. 喵星云摘要

**Decision**: **`ygm_ai_report`** 已存高光与异常 JSON；补全 **生成流水线**（录像就绪 → 异步分析 → 更新 `ygm_order_video.ai_processed` 与报告行），接口侧重 **监护人查询订单报告** 与 **无录像降级文案**。

**Rationale**: 避免再建与 `order_id` 1:1 的重复表。

**Alternatives considered**: 报告仅存 OSS 文件 — 不利于结构化检索与 SC-006 统计。

## 未决项

无。若产品后续将「平台仲裁」做成复杂工作流，再在 plan 修订中引入独立流程服务评估。
