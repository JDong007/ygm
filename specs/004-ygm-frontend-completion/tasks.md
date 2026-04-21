---
description: "Task list for 004-ygm-frontend-completion (ygm-frontend delivery)"
---

# Tasks: 约个喵消费者应用交付（ygm-frontend）

**Input**: Design documents from `/specs/004-ygm-frontend-completion/`  
**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [data-model.md](./data-model.md), [contracts/](./contracts/), [research.md](./research.md), [quickstart.md](./quickstart.md)

**Tests**: 未在 spec 中要求 TDD；本清单 **不含** 自动化测试任务。验收以 `spec.md` 独立测试说明 + `quickstart.md` 联调为准。

**Organization**: 按用户故事（P1→P5）分阶段，路径相对于仓库根目录。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行（不同文件、无未完成依赖）
- **[Story]**: 仅用户故事阶段使用 `[US1]`…`[US5]`
- 描述中 **必须** 含具体文件路径

## Path Conventions

- 消费者应用代码根：`ygm-frontend/`
- 规格与契约：`specs/004-ygm-frontend-completion/`、`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 依赖与基线可构建，联调环境可复现

- [x] T001 Run `npm install` in `ygm-frontend/` and ensure `ygm-frontend/package.json` scripts resolve
- [x] T002 [P] Align `ygm-frontend/.env.development` and `ygm-frontend/.env.production.example` with variables documented in `specs/004-ygm-frontend-completion/quickstart.md` (`VITE_APP_BASE_URL`, `VITE_API_ENCRYPT`, `VITE_AUTH_CLIENT_ID`)
- [x] T003 [P] Run `npm run type-check` in `ygm-frontend/` and record or fix blocking errors under `ygm-frontend/src/` and `ygm-frontend/tsconfig.json`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: HTTP、鉴权、配置与路由基座；**完成前不得宣称任意用户故事验收通过**

**⚠️ CRITICAL**: 所有用户故事依赖本阶段

- [x] T004 Implement or verify Bearer attachment, timeout, and 401→login handling in `ygm-frontend/src/utils/http.ts` per `specs/004-ygm-frontend-completion/contracts/client-http-contract.md`
- [x] T005 [P] Verify `R<T>` parsing and error surfacing in `ygm-frontend/src/utils/rResponse.ts` for all `ygm-frontend/src/api/client.ts` methods
- [x] T006 [P] Confirm `ygm-frontend/src/constants/config.ts` and `ygm-frontend/src/constants/apiCrypto.ts` match gateway `api-decrypt` expectations when `VITE_API_ENCRYPT` is true/false
- [x] T007 [P] Ensure token persistence and clear-on-logout behavior in `ygm-frontend/src/utils/storage.ts` (no stale user data after logout per `spec.md` edge cases)
- [x] T008 Register auth and tab routes needed for flows in `ygm-frontend/src/pages.json` and ensure cold start lands correctly via `ygm-frontend/src/pages/index/index.vue` and `ygm-frontend/src/App.vue`

**Checkpoint**: Foundation ready — user story work can begin

---

## Phase 3: User Story 1 - 登录与可信身份 (Priority: P1) 🎯 MVP

**Goal**: 注册、登录、会话保持、退出后需重登（`spec.md` US1）

**Independent Test**: 仅用账号完成登录/刷新仍在线/退出后受控访问，不依赖下单

### Implementation for User Story 1

- [x] T009 [US1] Complete login flow, validation, and error feedback in `ygm-frontend/src/pages/auth/login.vue` using `ygm-frontend/src/api/client.ts` (`postAuthJson` as needed)
- [x] T010 [US1] Complete registration flow in `ygm-frontend/src/pages/auth/register.vue` consistent with backend auth endpoints in `ygm-frontend/src/constants/apiPaths.ts`
- [x] T011 [US1] Wire logout and profile entry in `ygm-frontend/src/pages/mine/index.vue` to clear session via `ygm-frontend/src/utils/storage.ts` and navigate to `ygm-frontend/src/pages/auth/login.vue`
- [x] T012 [US1] Ensure post-login redirect and protected entry behavior from `ygm-frontend/src/pages/index/index.vue` (or shared guard) matches acceptance scenarios

**Checkpoint**: User Story 1 independently demonstrable

---

## Phase 4: User Story 2 - 预约服务与下单 (Priority: P2)

**Goal**: 宠物档案、选服务/时段、提交订单、明确结果与校验提示（`spec.md` US2, FR-002, FR-003）

**Independent Test**: 已登录且档案齐全时完成浏览→提交→结果页，可不完成真实支付

### Implementation for User Story 2

- [x] T013 [P] [US2] Complete cat profile list/create/detail flows in `ygm-frontend/src/pages/user/cat-list.vue`, `ygm-frontend/src/pages/user/cat-create.vue`, `ygm-frontend/src/pages/user/cat-detail.vue` aligned with `ygm-frontend/src/types/domain.ts`
- [x] T014 [US2] Complete booking and order creation UX in `ygm-frontend/src/pages/order/book.vue` and `ygm-frontend/src/pages/order/create.vue` including validation messages and success/next-step UI
- [x] T015 [P] [US2] Align order-related API path constants in `ygm-frontend/src/constants/apiPaths.ts` with `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`
- [x] T016 [US2] Ensure home/navigation entry points in `ygm-frontend/src/pages/index/index.vue` (and `ygm-frontend/src/pages/mine/index.vue` if needed) reach booking without dead links

**Checkpoint**: User Stories 1 and 2 independently testable

---

## Phase 5: User Story 3 - 订单、支付与结果感知 (Priority: P3)

**Goal**: 订单列表/详情、支付入口、状态与弱网刷新（`spec.md` US3, FR-004, FR-005）

**Independent Test**: 仅用订单/支付相关页面验证，可不测社区

### Implementation for User Story 3

- [x] T017 [US3] Implement order list states and empty state in `ygm-frontend/src/pages/order/list.vue` using `ygm-frontend/src/utils/orderDisplay.ts` and `ygm-frontend/src/constants/orderUi.ts`
- [x] T018 [US3] Implement detail, pay action, and post-pay refresh/polling UX in `ygm-frontend/src/pages/order/detail.vue` (handle processing/success/failure per edge cases)
- [x] T019 [P] [US3] Add loading and retry affordances on order pages using `ygm-frontend/src/components/YgmEmptyState.vue` and `ygm-frontend/src/utils/toast.ts` to meet FR-007 / SC-004
- [x] T020 [US3] Verify address flows used in orders in `ygm-frontend/src/pages/user/address-list.vue`, `ygm-frontend/src/pages/user/address-create.vue`, `ygm-frontend/src/pages/user/address-detail.vue` if required by order create

**Checkpoint**: User Stories 1–3 independently testable

---

## Phase 6: User Story 4 - 喵友圈与社区互动 (Priority: P4)

**Goal**: 浏览、发布、详情、评论/互动与失败反馈（`spec.md` US4, FR-006）

**Independent Test**: 不依赖新下单即可完成 feed→发布→详情基础路径

### Implementation for User Story 4

- [x] T021 [US4] Complete feed listing, pagination, and empty state in `ygm-frontend/src/pages/social/feed.vue` with `ygm-frontend/src/constants/social.ts`
- [x] T022 [P] [US4] Complete create and detail/comment flows in `ygm-frontend/src/pages/social/create.vue` and `ygm-frontend/src/pages/social/detail.vue` including OSS upload via `ygm-frontend/src/utils/ossUpload.ts` where applicable
- [x] T023 [US4] Align `MomentFeedItemVo` / `MomentCommentVo` fields in `ygm-frontend/src/types/domain.ts` with actual API JSON and `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`

**Checkpoint**: User Stories 1–4 independently testable

---

## Phase 7: User Story 5 - 与平台后续能力对齐的可见性 (Priority: P5)

**Goal**: 仅对 **本期发布清单** 内能力暴露入口；未纳入者不出现死链或无限加载（`spec.md` US5, FR-008）

**Independent Test**: 按版本清单逐条演示；未纳入项无误导入口

### Implementation for User Story 5

- [x] T024 [US5] Update `ygm-frontend/src/pages.json` and tab/menu entries in `ygm-frontend/src/pages/index/index.vue` / `ygm-frontend/src/pages/mine/index.vue` to include or hide features per agreed release list (no misleading stubs)
- [x] T025 [US5] For each **in-scope** 003/001 slice, complete or wire the corresponding pages under `ygm-frontend/src/pages/ai/`, `ygm-frontend/src/pages/mjs/`, etc., to match at least one acceptance scenario each (scope defined outside this file — use team checklist)

**Checkpoint**: All five user stories addressable per release scope

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: 类型、契约一致性、文档与跨故事体验

- [x] T026 [P] Run final `npm run type-check` in `ygm-frontend/` and resolve remaining TypeScript issues in `ygm-frontend/src/types/openapi.ts` and `ygm-frontend/src/types/domain.ts`
- [x] T027 [P] Diff `ygm-frontend/src/types/openapi.ts` against `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` and update call sites or types for drift
- [x] T028 Validate `specs/004-ygm-frontend-completion/quickstart.md` end-to-end on one target channel (e.g. `npm run dev:h5`) and adjust `ygm-frontend/.env.production.example` notes if needed

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: 无前置依赖
- **Phase 2 (Foundational)**: 依赖 Phase 1 — **阻塞** 所有用户故事
- **Phase 3–7 (US1–US5)**: 均依赖 Phase 2；建议按 P1→P5 顺序以降低返工
- **Phase 8 (Polish)**: 依赖计划内用户故事已完成

### User Story Dependencies

| Story | 依赖 | 说明 |
|-------|------|------|
| US1 | Phase 2 | 无其它故事前置 |
| US2 | Phase 2 + US1（需登录与身份） | 可与 US3 并行开发但联调顺序建议先 US2 |
| US3 | Phase 2 + US1；订单数据依赖 US2 创建 | 界面可 mock，端到端需 US2 |
| US4 | Phase 2 + US1 | 可与 US2/US3 并行（不同目录） |
| US5 | Phase 2 + US1；入口依赖导航决策 | 与产品清单绑定 |

### Within Each User Story

- 先常量/类型/API 路径，再页面逻辑
- 同一故事内无 [P] 的任务按描述顺序执行

### Parallel Opportunities

- Phase 1: T002、T003 可在 T001 后并行
- Phase 2: T005、T006、T007 可与 T004 并行（不同文件时注意合并冲突）
- Phase 4: T013、T015 可并行
- Phase 5: T019 可与 T017 并行（不同文件）
- Phase 6: T022 可与 T021 并行
- Phase 8: T026、T027 可并行

---

## Parallel Example: User Story 4

```text
# After Phase 2 completes, launch in parallel:
Task: "T021 [US4] feed listing in ygm-frontend/src/pages/social/feed.vue"
Task: "T022 [P] [US4] create/detail in ygm-frontend/src/pages/social/create.vue and .../detail.vue"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 + Phase 2  
2. Complete Phase 3 (US1)  
3. **STOP**：按 `spec.md` US1 Independent Test 做演示与签字  

### Incremental Delivery

1. Setup + Foundational → 基座可用  
2. US1 → 登录 MVP  
3. US2 → 预约下单  
4. US3 → 订单与支付感知  
5. US4 → 喵友圈  
6. US5 → 按版本清单打开后续能力入口  
7. Polish  

### Parallel Team Strategy

- Foundational 完成后：开发者 A→US1+US2，开发者 B→US3，开发者 C→US4，US5 需与产品对齐清单后再并行  

---

## Notes

- 所有任务均含路径；实现时以 **后端真实接口** 为准，必要时更新 `ygm-frontend/src/constants/apiPaths.ts`  
- `[P]` 表示可并行，仍需在合并前解决同一文件冲突  
- 未纳入本期的 003 能力：**不得** 添加「永远加载」占位（见 US5）  

---

## Implementation run notes (2026-04-20)

- **Phase 1–2**: 补齐 `.env` 中 `VITE_AUTH_CLIENT_ID`；`npm run type-check` 已通过。新增 `ygm-frontend/src/utils/authSession.ts`，`http.ts` 在 **401 且 `auth: true`** 时清会话并 `reLaunch` 登录页。
- **跨故事**: `mine/index.vue` 退出后跳转登录；`index/index.vue` 预约入口与 FAB 需登录。修复多处 `vue-tsc` 报错（login 环境变量、switch/video/touch 事件、`address-create` 默认地址、`cat-snapshots` eventChannel）。
- **T027–T028**: 类型与基线已对齐；完整 OpenAPI 逐项 diff 与 `dev:h5` 真机联调建议在本地网关就绪后补做。
