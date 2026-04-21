# Implementation Plan: 消费者端剩余功能完善

**Branch**: `005-complete-remaining-frontend` | **Date**: 2026-04-20 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/005-complete-remaining-frontend/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

在 `**ygm-frontend`** 中 **补齐** 约个喵消费者应用已部分对接后端但仍 **未端到端可验收** 的能力：按 spec 用户故事 **P1 主路径闭环 → P2 档案/地址/预约 → P3 社区 → P4 扩展能力（版本清单）**，消除半套界面、静默失败、状态不同步与误导入口。

技术路线：沿用现有 **TypeScript + Vue 3 + uni-app** 工程；以 **差距分析（spec FR / 验收场景 vs 当前页面行为）** 驱动改动的最小集合；契约仍以 `**specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`** 与网关约定为准，不扩大后端范围。

## Technical Context

**Language/Version**: TypeScript 5.x（`vue-tsc`）、Vue 3.5.x、uni-app 3.x（`@dcloudio/uni-app`）  
**Primary Dependencies**: uni-app / Vite、vue-i18n、crypto-js、jsencrypt（与网关 `api-decrypt` 对齐）  
**Storage**: N/A（本地：`uni` 存储 + 业务封装；无服务端 DB）  
**Testing**: `npm run type-check`；端到端以目标渠道手工 + 版本清单验收为主  
**Target Platform**: H5、微信小程序、App 等（与 `package.json` 脚本及发布计划一致）  
**Project Type**: cross-platform consumer app（`ygm-frontend` 增量完善）  
**Performance Goals**: 对齐 spec **SC-002**：核心列表/详情在弱网下 **10 秒内**须有加载、内容或错误反馈  
**Constraints**: `VITE_APP_BASE_URL`；默认请求超时 30s；登录类 `api-decrypt`；401 清会话与重登（既有 `authSession` / `http` 行为）  
**Scale/Scope**: 按 **用户故事优先级** 分批合入；P4 扩展项以 **发布前冻结清单** 为界，未列入项不增加误导入口  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*


| 原则                     | 本特性结论                                                    |
| ---------------------- | -------------------------------------------------------- |
| I. Specification-first | **Pass** — 以 `spec.md` FR/场景为验收基准；改动映射到用户故事。             |
| II. C 端一等交付            | **Pass** — 全部工作在 `ygm-frontend`，不推迟契约对齐。                 |
| III. 后端为权威             | **Pass** — 不新增业务规则于前端；仅补 UI/状态/导航与契约一致。                  |
| IV. 契约对齐               | **Pass** — `contracts/` 引用 OpenAPI；类型与 `ApiPaths` 随契约更新。 |
| V. 质量与安全               | **Pass** — 合并前 `vue-tsc`；无密钥入库；沿用加密与 Bearer 约定。          |


**Gate result**: **Proceed**。无违例需写入 Complexity Tracking。

**Post-Phase 1 re-check**: `research.md`、`data-model.md`、`contracts/`、`quickstart.md` 与上述门禁一致。

## Project Structure

### Documentation (this feature)

```text
specs/005-complete-remaining-frontend/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
└── tasks.md              # /speckit.tasks — NOT created by /speckit.plan
```

### Source Code (repository root)

```text
ygm-frontend/
├── package.json
├── vite.config.ts
└── src/
    ├── api/client.ts
    ├── constants/apiPaths.ts
    ├── constants/config.ts
    ├── pages/
    │   ├── auth/
    │   ├── order/
    │   ├── user/
    │   ├── social/
    │   ├── mjs/
    │   ├── ai/
    │   ├── mine/
    │   └── index/
    ├── components/
    ├── utils/              # http, authSession, rResponse, toast, oss, …
    └── types/

# 后端与网关不在本特性修改范围内（除非契约联调需文档或类型同步）
```

**Structure Decision**: 单一消费者工程 `**ygm-frontend`**；本特性为 **增量完善**，优先修改与 spec 缺口对应的 `pages/`** 与共享 `utils/` / `constants/`。

## Complexity Tracking

*无宪法违例需论证。*