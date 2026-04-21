# Implementation Plan: 约个喵消费者应用交付（ygm-frontend）

**Branch**: `004-ygm-frontend-completion` | **Date**: 2026-04-20 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/004-ygm-frontend-completion/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

交付 **约个喵 C 端消费者应用**：在仓库 `ygm-frontend` 中完成与 **网关 + 后端契约** 对齐的页面与流程，覆盖 **登录/注册、宠物档案、预约下单、订单与支付状态、喵友圈**，并按版本清单接入 **001 / 003** 中已纳入的后续能力切片。

技术路线：**TypeScript + Vue 3 + uni-app** 跨端应用；经统一 **HTTP 客户端** 访问网关，解析后端 **R 包络**；鉴权与敏感接口行为与现有 `ApiClient`、`http` 工具链一致。详细决策见 [research.md](./research.md)；端侧数据与状态见 [data-model.md](./data-model.md)；联调契约见 [contracts/](./contracts/)。

## Technical Context

**Language/Version**: TypeScript 5.x（`vue-tsc`）、Vue 3.5.x、uni-app 3.x（`@dcloudio/uni-app`）  
**Primary Dependencies**: uni-app / Vite、vue-i18n、crypto-js、jsencrypt（与网关 `api-decrypt` 对齐）  
**Storage**: N/A（持久化：各端 `uni` 存储 API + 业务封装；无独立服务端数据库）  
**Testing**: `npm run type-check`（`vue-tsc --noEmit`）；端到端以目标渠道（H5 / 小程序等）手工与版本清单验收为主  
**Target Platform**: H5、微信小程序、App 等多端（以 `package.json` scripts 与发布计划为准）  
**Project Type**: cross-platform consumer mobile/web app（`ygm-frontend`）  
**Performance Goals**: 首屏与列表在弱网下 **10 秒内**须有加载或可重试反馈（对齐 spec SC-004）；交互保持各端流畅滚动与可点击反馈  
**Constraints**: 网关 `VITE_APP_BASE_URL`；请求超时默认 30s；登录类请求默认 **RSA 头 + AES 体**（`VITE_API_ENCRYPT` 可关）；须兼容 Sa-Token Bearer 与 401 重登  
**Scale/Scope**: 全量消费者主路径页面（`src/pages/**` 为主）+ 共享工具与类型；与 001 OpenAPI 契约增量同步  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status |
|------|--------|
| `.specify/memory/constitution.md` ratified principles | **Deferred** — 文件仍为占位模板，未定义可执行原则 |
| Spec-first alignment | **Pass** — 实现范围以 [spec.md](./spec.md) FR/SC 与 Assumptions 为准 |
| Consumer-only scope | **Pass** — 不包含管理后台；代码边界在 `ygm-frontend` |
| Contract alignment | **Pass** — HTTP 与路径以仓库内 **C 端 OpenAPI** 及网关 StripPrefix 为准（见 [contracts/](./contracts/)） |

**Gate result**: **Proceed**. 未批准之 Constitution 条款不阻塞本特性；待项目执行 `/constitution` 或替换模板后，在后续特性中补全合规检查。

**Post-Phase 1 re-check**: 设计产物（`research.md`、`data-model.md`、`contracts/`、`quickstart.md`）与上述 gates 一致；无新增违例。

## Project Structure

### Documentation (this feature)

```text
specs/004-ygm-frontend-completion/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
ygm-frontend/
├── package.json
├── vite.config.ts
├── tsconfig.json
└── src/
    ├── main.ts
    ├── App.vue
    ├── pages.json
    ├── api/
    │   └── client.ts              # ApiClient：GET/POST、R 包络、upload、postAuthJson
    ├── constants/
    │   ├── config.ts              # VITE_APP_BASE_URL、超时、加密开关、auth client id
    │   ├── apiPaths.ts
    │   └── ...
    ├── pages/
    │   ├── auth/                  # login, register
    │   ├── index/
    │   ├── order/                 # list, detail, create, book
    │   ├── user/                  # cats, address, avatar
    │   ├── social/                # feed, create, detail
    │   ├── mjs/                   # cleaner flows, safety
    │   └── ai/
    ├── components/
    ├── composables/
    ├── types/
    │   ├── domain.ts
    │   └── openapi.ts
    └── utils/                     # http, storage, oss, toast, encrypt, ...

# 后端与网关不在本特性修改范围内（Java 多模块仓库其他目录）
```

**Structure Decision**: 单一前端工程 **`ygm-frontend`**，页面按业务域分子目录；共享逻辑在 `utils/`、`api/`、`types/`。契约与联调文档放在本 feature 目录 `contracts/`，权威 API 定义引用 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`。

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

*No mandatory constitution violations recorded.*
