<!--
Sync Impact Report
- Version change: (template placeholders) → 1.0.0
- Modified principles: N/A (initial ratification; replaced placeholder template)
- Added sections: Core Principles (5), Product & Delivery Scope, Development Workflow, Governance
- Removed sections: N/A
- Templates requiring updates:
  - .specify/templates/plan-template.md — ✅ Constitution Check 补充默认门禁说明
  - .specify/templates/spec-template.md — ✅ 无需结构性变更（规格仍以业务语言为主）
  - .specify/templates/tasks-template.md — ✅ 无需结构性变更
- Follow-up TODOs: none
-->

# 约个喵（YGM）项目 Constitution

## Core Principles

### I. Specification-first delivery

功能与改动 **MUST** 可追溯至规格与设计产物：`specs/<feature>/spec.md`、与之配套的 `plan.md` / `tasks.md`（若采用 Spec-Kit 流程）。口头需求 **MUST** 落盘为规格后再大规模实现。理由：多端、多服务下避免口径漂移与不可验收的「隐式需求」。

### II. Consumer App / 小程序 / H5 客户端为一等交付面

消费者侧应用 **MUST** 在仓库 `ygm-frontend`（uni-app + Vue 3 + TypeScript）中持续交付与演进，覆盖 **H5、微信小程序、App** 等已选渠道；**MUST** 与网关、`VITE_APP_BASE_URL` 及公开 API 契约（如 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`）对齐。理由：C 端是用户价值与商业闭环的直接载体，不得再以「暂不做前端」为由推迟契约与联调。

### III. Backend as source of business truth

业务规则、持久化与权限 **MUST** 以 Java 多模块服务（Spring Boot、Sa-Token、网关路由等）为权威实现；前端 **MUST NOT** 复制仅存在于后端的校验逻辑作为唯一防线（前端可做体验层校验与提示）。理由：多端共享同一套规则，避免分叉。

### IV. Contract alignment and integration discipline

服务间与前后端 **MUST** 以契约（OpenAPI、网关 StripPrefix 约定、R 包络等）为对齐基准；契约变更 **MUST** 伴随调用方与生成类型的更新。理由：减少联调成本与线上契约漂移。

### V. Quality, security, and simplicity

- **MUST**：`ygm-frontend` 合并前保持 `vue-tsc` 可通过；密钥与生产配置 **MUST NOT** 提交入库；登录与敏感请求 **MUST** 遵守网关加密与 Bearer 约定。
- **SHOULD**：后端模块在变更点补充或维护自动化测试；复杂度增加 **SHOULD** 在 plan 中说明理由（Complexity Tracking）。
- **SHOULD**：遵循 YAGNI；无正当理由不增加并行技术栈。

## Product & Delivery Scope

本宪法采用 **正面表述** 定义交付重心（不再使用「不做 App/小程序」「不做管理端」之类排他句作为固定条文）。

- **消费者客户端**：`ygm-frontend`，多端发布策略以团队计划为准；与 spec 中用户故事、成功标准对齐验收。
- **后端与网关**：现有微服务与网关 **MUST** 为 C 端与契约提供稳定能力；新能力优先通过规格拆分与增量契约落地。
- **管理端 / 运营端界面**：范围 **由各自特性规格单独约定**；本宪法不预设「禁止」或「必须」，避免与产品阶段冲突。

## Development Workflow

- 特性分支、代码评审与合并策略遵循团队现有 Git 流程；**MUST** 在 PR 描述中说明与规格或缺陷单的对应关系（若适用）。
- 采用 Spec-Kit 时：**MUST** 在 constitution 修订后检查 `plan.md` 中 Constitution Check 是否仍成立。
- 发布前 **SHOULD** 完成目标渠道（至少一种）端到端冒烟：登录、主路径、关键接口错误态。

## Governance

本 Constitution **优先于** 未成文的惯例；与本文冲突的旧文档 **以本文为准**。

- **修订**：任何原则或范围变更 **MUST** 更新本文版本号、**Last Amended** 日期，并在文首 HTML 注释中保留 Sync Impact Report。
- **版本号**：语义化 `MAJOR.MINOR.PATCH` — 删除/重定义原则或治理条款 → MAJOR；新增原则或实质性扩展 → MINOR；措辞澄清 → PATCH。
- **合规**：评审 **SHOULD** 对照 Core Principles；重大偏离 **MUST** 在 Complexity Tracking 或规格 Assumptions 中说明。

**Version**: 1.0.0 | **Ratified**: 2026-04-20 | **Last Amended**: 2026-04-20
