# Quickstart: 003 后续能力（开发）

**Feature**: 003-follow-on-capabilities  
**Date**: 2026-04-18

**前提**: 已按 `001` 的 [quickstart](../001-cat-care-platform/quickstart.md) 完成基线库与 `update_cat_care_ygm_core.sql`；网关与各服务可启动。

## 1. 应用增量 DDL

将本特性增量脚本同步到可执行迁移（与团队约定二选一）：

| 方式 | 说明 |
|------|------|
| 开发环境直跑 | `mysql ... < specs/003-follow-on-capabilities/contracts/sql-schema-follow-on.sql` |
| 仓库惯例 | 将同等语义合并入 `script/sql/update/` 下的增量文件，并在 CI 脚本中校验与 `specs` 合约一致 |

执行后应存在：`ygm_order_dispute`、`ygm_order_dispute_event`、`ygm_lost_cat_match_candidate`、`ygm_tnr_activity`、`ygm_tnr_signup`。

可选：执行 `script/sql/update/alter_ygm_sys_config_ai_assistant.sql`，写入 `ai_assistant_daily_cap`（猫咪助手每日用户消息上限，默认 30）。

## 2. 契约与联调

- **全量路径**：`001` 的 `openapi-app-cat-care.yaml` + 本目录 `openapi-app-follow-on.yaml`（增量）。
- 网关注册：为 `dispute` / `lostcat` / `welfare-map` / `mall` / `insight` 等路径配置 StripPrefix 与鉴权；回调类路径仍遵循各环境白名单约定。

## 3. 模块落地建议（实现顺序）

1. **P1** `ygm-order`：诉求创建、查询、阶段流转；聚合 `ygm-pay` 退款展示字段。  
2. **P2** `ygm-social`（或当前承接寻猫的模块）：线索、候选匹配写入与查询。  
3. **P3** `ygm-ai`：会话与消息已建模，补全策略与安全过滤。  
4. **P4** 投喂点查询 + `ygm_tnr_activity` / `ygm_tnr_signup` API。  
5. **P5** 商城：基于 `ygm_mall_*` 打通下单、支付、物流可见字段。  
6. **P6** `ygm-ai` + 订单读：`ygm_ai_report` / `ygm_order_video` 异步流水线。

## 4. 验证

- 契约一致性：`bash script/check_cat_care_contracts.sh`（已校验 `openapi-app-follow-on.yaml` specs 与 `ygm-cat-care-contract-tools` 副本一致）。  
- 对纠纷与助手 **各保留一套** 可自动化断言的验收用例（状态机与 `visit_level`）。

## 5. 相关文档

| 文档 | 路径 |
|------|------|
| 产品 spec | [spec.md](./spec.md) |
| 实施计划 | [plan.md](./plan.md) |
| 数据模型 | [data-model.md](./data-model.md) |
| 调研 | [research.md](./research.md) |
