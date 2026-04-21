# Implementation Plan: 平台后续能力（续 001）

**Branch**: `003-follow-on-capabilities` | **Date**: 2026-04-18 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `/specs/003-follow-on-capabilities/spec.md`

## Summary

在 `001-cat-care-platform` 已有契约与 DDL（服务订单、商城、寻猫、AI 会话、投喂点、喵星云报告等）基础上，本特性把工作拆成 **六条可独立交付的价值切片**：订单诉求与退款可见性、寻猫与匹配、猫咪助手、地图与 TNR 意向、商城履约闭环、服务摘要展示。实现上 **复用现有 ygm 多模块架构**（`ygm-order`、`ygm-social` / 公益相关、`ygm-ai`、`ygm-pay` 等），对 **001 合约中尚未覆盖的表与接口** 以 `contracts/sql-schema-follow-on.sql` 与 `contracts/openapi-app-follow-on.yaml` 增量定义；**不**在本仓库实现 App/管理端 UI。

## Technical Context

**Language/Version**: Java 17，Spring Boot 3.5.x（与根 `pom.xml` 一致）  
**Primary Dependencies**: MyBatis-Plus；Sa-Token；Redis；Dubbo；Spring AI Alibaba（猫咪助手）；对象存储（现有 OSS 接入）；微信/支付宝支付与退款（已有 `ygm-pay` 与 commons-pay 封装）  
**Storage**: MySQL（主业务）；Redis（会话/热点）；现有 OSS（图片/视频）；可选 Elasticsearch（列表检索，与 001 一致）  
**Testing**: JUnit 5；契约/OpenAPI 校验脚本（与 `script/check_cat_care_contracts.sh` 族一致）；关键链路集成测试  
**Target Platform**: 供 App / 小程序 / 独立前端经网关调用的 HTTP API（本仓无页面）  
**Project Type**: 微服务后端（多模块 `ygm-modules/*`）  
**Performance Goals**: 与 001 计划一致：核心读接口 p95 约 200ms 量级；异步作业（录像摘要、图像匹配）不阻塞主路径  
**Constraints**: 多租户与租户隔离；纠纷与影像摘要涉及隐私与合规；助手回答 **非医疗诊断** 边界必须可测  
**Scale/Scope**: 六条故事可分阶段上线；首期可只落地 P1+P2，其余并行准备

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

`.specify/memory/constitution.md` 仍为占位模板，故以下门禁对齐 **001 实施计划与仓库既有约定**，而非未落地的宪章条文：

- ✅ **API-first / 无本仓前端**：仅交付网关后可调用的接口与契约，与 `001` scope 一致。  
- ✅ **模块化**：新能力落在既有或明确的新增 `ygm-modules` 子模块，避免「巨石」跨层调用。  
- ✅ **契约与 DDL 可追溯**：增量 DDL 与 OpenAPI 放在本 feature 的 `contracts/`，并与 `script/sql/update/` 迁移策略对齐（见 quickstart）。  
- ✅ **可观测**：沿用结构化日志与分布式追踪（与全局配置一致）。  
- ⚠️ **测试**：以契约测试与集成测试为主；单元测试覆盖核心领域规则（纠纷状态机、退款状态展示逻辑等）。  

**Post-design**: Phase 1 产出的 `data-model.md` / OpenAPI / follow-on DDL 与上述门禁一致；无额外违规需记入 Complexity Tracking。

## Phase 0 & Phase 1 Outputs (this command)

| Phase | Artifact | Path |
|--------|-----------|------|
| 0 | 技术决策与备选方案 | [research.md](./research.md) |
| 1 | 实体与表映射、状态说明 | [data-model.md](./data-model.md) |
| 1 | 增量 DDL | [contracts/sql-schema-follow-on.sql](./contracts/sql-schema-follow-on.sql) |
| 1 | 增量 OpenAPI（路径草案） | [contracts/openapi-app-follow-on.yaml](./contracts/openapi-app-follow-on.yaml) |
| 1 | 联调与迁移说明 | [quickstart.md](./quickstart.md) |

Phase 2（`tasks.md` 拆解实现任务）由 **`/speckit.tasks`** 生成，本命令 **不** 创建 `tasks.md`。

## Project Structure

### Documentation (this feature)

```text
specs/003-follow-on-capabilities/
├── plan.md                 # 本文件
├── research.md             # Phase 0
├── data-model.md           # Phase 1
├── quickstart.md           # Phase 1
├── contracts/
│   ├── sql-schema-follow-on.sql
│   └── openapi-app-follow-on.yaml
├── spec.md
└── tasks.md                # Phase 2（/speckit.tasks，非本命令输出）
```

### Source Code (repository root)

```text
ygm-modules/
├── ygm-order/          # 订单诉求、订单侧退款状态聚合、服务订单详情中的喵星云/摘要入口
├── ygm-social/       # 喵友圈扩展；寻猫启示/线索可与动态并列或独立 Controller（按域划分）
├── ygm-ai/            # AI 会话、消息、喵星云报告生成任务与查询
├── ygm-pay/          # 支付/退款流水；纠纷同意后驱动退款时与订单/诉求联动
├── ygm-resource/      # 上传、媒体元数据（线索图、地图照片等）
└── （可选新增）ygm-mall/  # 若商城从单模块拆出；否则置于与 001 设计一致的模块

ygm-api/
└── ygm-api-order|ygm-api-social|ygm-api-ai|ygm-api-pay/  # Dubbo API 与 VO，按依赖方向增量

script/
├── config/nacos/          # 网关路由、白名单、各服务 data-id
└── sql/update/            # 可执行的增量迁移，内容应与 specs 合约同步
```

**Structure Decision**: 与现有 ygm 微服务拆分一致：**订单绑定**能力优先放在 `ygm-order`；**社区/寻猫/地图**与 `ygm-social` 或公益域相邻，避免订单模块膨胀；**AI 与喵星云**集中在 `ygm-ai`；**支付退款状态**以 `ygm-pay` 为资金真相源，订单与诉求只展示聚合状态。

## Complexity Tracking

> 本特性无未解决的宪章违规；此处留空。若后续引入独立商城服务或工作流引擎，再补充对比说明。

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|--------------------------------------|
| — | — | — |
