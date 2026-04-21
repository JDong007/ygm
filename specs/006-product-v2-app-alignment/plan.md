# Implementation Plan: 约个喵 v2.0 消费者端与产品规划对齐

**Branch**: `006-product-v2-app-alignment` | **Date**: 2026-04-18 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `/specs/006-product-v2-app-alignment/spec.md`

**Note**: 本文件由 `/speckit.plan` 生成；执行任务列表见 `/speckit.tasks` 产出的 `tasks.md`（本命令不创建 `tasks.md`）。

## Summary

在 **`ygm-frontend`（uni-app + Vue 3 + TypeScript）** 现有页面与路由上，按 **v2.0 产品规划** 与 **`spec.md`（FR-001–FR-014）** 对齐：优先 **MVP / P1**（下单与订单追踪、支付与状态一致、信任与安全相关展示规则），其次 **P2**（喵友圈、商城与公益粮仓心智），再按路线图扩展 **P3**（领养、寻猫、救助地图、评价与 AI）。**冲突策略**：与当期冻结清单不一致的已上线流程须修正或收口（见 `spec.md` Clarifications 与 FR-014）；未就绪能力禁止假入口（FR-006/009）。

技术路径：**不更换** 传输层与鉴权约定；业务数据以 **Java 微服务 + 网关** 为权威，前端只做体验校验与展示；HTTP 形状以仓库 **OpenAPI** 与 **`contracts/client-http-contract.md`** 为对齐基准。

## Technical Context

**Language/Version**: TypeScript 5.x（`vue-tsc`）、Vue 3.5.x、uni-app 3.x（`@dcloudio/uni-app`）；后端对齐 Java 17 / Spring Boot 3.5.x（本特性以前端交付为主，后端仅联调依赖）。  
**Primary Dependencies**: `ygm-frontend` — Vite、uni-app 各端适配、`vue-i18n`、`crypto-js` / `jsencrypt`（与网关加密约定一致）；`uni` 存储封装。  
**Storage**: 客户端本地状态（`uni` storage）；业务持久化在后端 MySQL/Redis/OSS，不在前端复制为唯一数据源。  
**Testing**: 合并前 **`pnpm`/`npm` 脚本 `vue-tsc --noEmit`**；目标渠道 **至少一种** 端到端冒烟（登录、主路径、关键错误态）；契约与接口以联调与 OpenAPI 对照为主。  
**Target Platform**: **H5、微信小程序、App**（uni-app 条件编译）；优先保证 **微信小程序或 H5** 其一与 `SC-001`–`SC-002` 一致（与 `spec.md` Assumptions 一致）。  
**Project Type**: 多端消费者应用（uni-app 单仓）+ 后端 API 集成。  
**Performance Goals**: 与 **`spec.md` SC-002** 对齐：弱网下 **10 秒内** 出现加载中、内容或可重试错误，避免白屏无反馈。  
**Constraints**: 无密钥入库；Bearer / 加密头与 **`contracts/client-http-contract.md`** 一致；未启用能力不得误导（FR-005/006/009）。  
**Scale/Scope**: 全量 v2.0 能力分阶段落地；本特性 **文档与实现对齐** 的范围以 **产品冻结迭代清单** 为准（FR-013），实现上按模块（订单、社交、商城、喵洁士、AI 等）分批 PR。

## Constitution Check

*GATE: Phase 0 研究前必须通过；Phase 1 设计后再核对一次。*

| 原则 | 状态 | 说明 |
|------|------|------|
| **I. Specification-first** | ✅ | 本特性以 `specs/006-product-v2-app-alignment/spec.md` 与本 `plan.md` 为追溯基准。 |
| **II. C 端一等交付面** | ✅ | 交付物在 `ygm-frontend`；与网关、`VITE_APP_BASE_URL` 及 OpenAPI 对齐。 |
| **III. Backend as source of truth** | ✅ | 规则与权限以后端为准；前端不单独作为唯一防线。 |
| **IV. Contract alignment** | ✅ | HTTP/R 包络与 OpenAPI、`client-http-contract.md` 一致；变更走契约评审。 |
| **V. Quality & security** | ✅ | 合并前 `vue-tsc`；敏感配置不入库；401 与加密请求路径沿用现有工具模块。 |

**Post–Phase 1 复核**: `research.md` 已消除技术未决项；`contracts/` 已指向既有 HTTP 约定与模块边界；无违宪项，**Complexity Tracking** 留空。

## Project Structure

### Documentation (this feature)

```text
specs/006-product-v2-app-alignment/
├── plan.md              # 本文件
├── research.md          # Phase 0
├── data-model.md        # Phase 1（领域实体与前端关注点）
├── quickstart.md        # Phase 1（本地运行与冒烟）
├── contracts/           # Phase 1（HTTP 约定 + 模块/UI 边界）
└── tasks.md             # /speckit.tasks 生成（非本命令产出）
```

### Source Code (repository root)

```text
ygm-frontend/
├── src/
│   ├── api/                 # 按业务域拆分的 HTTP 客户端
│   ├── pages/               # 页面：order/、social/、user/、mjs/、ai/、auth/、mine/ 等
│   ├── components/        # 通用与 Ygm* 业务组件
│   ├── utils/             # http、authSession、rResponse、加密请求等
│   └── constants/         # config、环境基址
├── package.json
└── vite.config.ts（或 uni 配置）

# 后端（联调与契约来源，本特性不新建模块）
ygm-*/                     # 各微服务；网关 StripPrefix 与 OpenAPI 见 specs/001 等
```

**Structure Decision**: 本特性 **仅** 在 `ygm-frontend` 增量修改与补页；后端能力通过 **现有服务与契约** 暴露。若新增路由或 Tab，须同步 **`pages.json`**、导航入口与 **`contracts/ui-modules.md`**，避免 FR-014 所述「两套心智」。

## Complexity Tracking

> 无违宪例外；本表留空。

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |
