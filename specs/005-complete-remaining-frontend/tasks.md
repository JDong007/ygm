---

## description: "Task list for 005-complete-remaining-frontend (gap completion in ygm-frontend)"

# Tasks: 消费者端剩余功能完善

**Input**: Design documents from `/specs/005-complete-remaining-frontend/`  
**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [data-model.md](./data-model.md), [contracts/](./contracts/), [research.md](./research.md), [quickstart.md](./quickstart.md)

**Tests**: spec 未要求 TDD；本清单 **不含** 自动化测试任务。验收以 spec 场景 + `quickstart.md` + 版本清单为准。

**Organization**: 按用户故事 P1→P4；路径相对仓库根目录。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行（不同文件、无未完成依赖）
- **[Story]**: 仅 Phase 3–6（US1–US4）
- 描述 **必须** 含具体文件路径

## Path Conventions

- 代码：`ygm-frontend/`
- 契约：`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 基线可构建、环境可复现

- T001 Run `npm install` in `ygm-frontend/` and confirm scripts in `ygm-frontend/package.json` run
- T002 [P] Align `ygm-frontend/.env.development` and `ygm-frontend/.env.production.example` with `specs/005-complete-remaining-frontend/quickstart.md` and `specs/004-ygm-frontend-completion/quickstart.md` (`VITE_APP_BASE_URL`, `VITE_API_ENCRYPT`, `VITE_AUTH_CLIENT_ID`)
- T003 [P] Run `npm run type-check` in `ygm-frontend/` and fix any blocking errors in `ygm-frontend/src/` or `ygm-frontend/tsconfig.json`

---

## Phase 2: Foundational (Gap Analysis & Contracts)

**Purpose**: 差距与契约基线；**完成后**再按故事改页面

**⚠️ CRITICAL**: 用户故事实现应引用本阶段产出，避免盲目改 UI

- T004 Create `specs/005-complete-remaining-frontend/gap-matrix.md` mapping spec user stories US1–US4 to concrete `ygm-frontend/src/pages/`** files and current gaps (can be a table with status columns)
- T005 [P] Diff P1–P2 order/cat/address-related paths in `ygm-frontend/src/constants/apiPaths.ts` against `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` and note required call-site updates
- T006 [P] Verify session and 401 behavior still meets `spec.md` US1 scenario 3 using `ygm-frontend/src/utils/http.ts`, `ygm-frontend/src/utils/authSession.ts`, and `ygm-frontend/src/utils/userProfileCache.ts`
- T007 Audit tab and stack routes in `ygm-frontend/src/pages.json` for order/social/mine flows referenced in `spec.md` and remove or fix dead `uni.navigateTo` targets in `ygm-frontend/src/pages/index/index.vue` and `ygm-frontend/src/pages/mine/index.vue`

**Checkpoint**: Gap matrix + contract notes ready

---

## Phase 3: User Story 1 - 主路径闭环 (Priority: P1) 🎯 MVP

**Goal**: 预约 → 下单 → 订单列表/详情 → 支付与状态感知一致（`spec.md` US1, FR-001, FR-002, FR-007）

**Independent Test**: 单账号走通订单列表/详情与状态文案，可不测社区

### Implementation for User Story 1

- T008 [US1] Complete submit → next-step and error surfacing in `ygm-frontend/src/pages/order/book.vue` and `ygm-frontend/src/pages/order/create.vue` per `gap-matrix.md` and spec acceptance scenarios
- T009 [US1] Align order list states, empty state, and navigation to detail in `ygm-frontend/src/pages/order/list.vue` using `ygm-frontend/src/utils/orderDisplay.ts` and `ygm-frontend/src/constants/orderUi.ts`
- T010 [US1] Implement pay action, processing state, and post-return refresh in `ygm-frontend/src/pages/order/detail.vue` to meet spec edge cases for delayed payment confirmation
- T011 [P] [US1] Ensure `ygm-frontend/src/pages/mine/index.vue` and `ygm-frontend/src/pages/index/index.vue` expose working entry points to orders and booking without dead links
- T012 [US1] Add or tighten loading/error affordances on order pages using `ygm-frontend/src/components/YgmEmptyState.vue` and `ygm-frontend/src/utils/toast.ts` for SC-002

**Checkpoint**: US1 demonstrable on target channel

---

## Phase 4: User Story 2 - 档案、地址与预约细节 (Priority: P2)

**Goal**: 猫咪档案、服务地址、预约校验与空状态（`spec.md` US2, FR-003）

**Independent Test**: 不依赖支付成功即可完成档案与地址 CRUD 与预约校验

### Implementation for User Story 2

- T013 [P] [US2] Fix validation, feedback, and list/detail refresh for cats in `ygm-frontend/src/pages/user/cat-list.vue`, `ygm-frontend/src/pages/user/cat-create.vue`, `ygm-frontend/src/pages/user/cat-detail.vue`
- T014 [P] [US2] Fix validation and default-address behavior (if applicable) in `ygm-frontend/src/pages/user/address-list.vue`, `ygm-frontend/src/pages/user/address-create.vue`, `ygm-frontend/src/pages/user/address-detail.vue`
- T015 [US2] Ensure `ygm-frontend/src/pages/order/book.vue` enforces required cat/address selections with clear messages per spec scenario 3
- T016 [US2] Verify snapshot picker flows if used by booking in `ygm-frontend/src/pages/user/cat-snapshots.vue` for event channel and storage keys（与 `constants/bookingPickKeys.ts` 统一）

**Checkpoint**: US1 + US2 independently testable

---

## Phase 5: User Story 3 - 喵友圈闭环 (Priority: P3)

**Goal**: Feed、发布、详情、评论与失败/审核反馈（`spec.md` US3, FR-004）

**Independent Test**: Feed → publish → detail without new order

### Implementation for User Story 3

- T017 [US3] Fix loading, empty, and error states in `ygm-frontend/src/pages/social/feed.vue` using `ygm-frontend/src/constants/social.ts`
- T018 [P] [US3] Fix publish feedback and media upload errors in `ygm-frontend/src/pages/social/create.vue` with `ygm-frontend/src/utils/ossUpload.ts`
- T019 [US3] Fix comment, like, and detail error handling in `ygm-frontend/src/pages/social/detail.vue` including video layout handlers if needed
- T020 [US3] Align `MomentFeedItemVo` / comment types in `ygm-frontend/src/types/domain.ts` with live API responses for stories US3

**Checkpoint**: US1–US3 independently testable

---

## Phase 6: User Story 4 - 扩展能力 (Priority: P4)

**Goal**: 版本清单内能力可达、有状态；未纳入项无误导入口（`spec.md` US4, FR-006）

**Independent Test**: 按冻结清单逐条演示

### Implementation for User Story 4

- T021 [US4] Update `specs/005-complete-remaining-frontend/gap-matrix.md` with **frozen P4 release list** (from product) and map each item to pages under `ygm-frontend/src/pages/mjs/` and `ygm-frontend/src/pages/ai/`（产品清单下达后替换占位表）
- T022 [US4] Adjust `ygm-frontend/src/pages/mine/index.vue` and `ygm-frontend/src/pages.json` so only in-scope extension links are visible; remove or relabel misleading entries per spec acceptance scenario 2（「更多」区已标注联调与清单约束；未改 `pages.json` 路由）
- T023 [US4] Complete or fix primary flows for in-scope items in `ygm-frontend/src/pages/mjs/become-cleaner.vue`, `ygm-frontend/src/pages/mjs/safety-level.vue`, `ygm-frontend/src/pages/mjs/level-thresholds.vue`, `ygm-frontend/src/pages/ai/score.vue` as required by the frozen list（页面侧已有加载/错误态；细则随产品冻结清单回归）

**Checkpoint**: P4 matches signed checklist

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: 类型、契约一致性、弱网与文档

- T024 [P] Run final `npm run type-check` in `ygm-frontend/` and fix residual issues in `ygm-frontend/src/types/openapi.ts`
- T025 [P] Reconcile `ygm-frontend/src/types/openapi.ts` and `ygm-frontend/src/constants/apiPaths.ts` with `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` after all story edits
- T026 [P] Pass SC-002 spot-check: confirm order and social list pages show loading or error within 10s under throttled network using `ygm-frontend/src/utils/http.ts` timeout settings（验收步骤见 `quickstart.md`）
- T027 Update `specs/005-complete-remaining-frontend/quickstart.md` with final env notes and link to `gap-matrix.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- Phase 1 → Phase 2 → Phase 3–6 → Phase 7
- **US2** depends on **US1** for stable order path context (can parallelize UI files with care)
- **US3** can start after Phase 2; full regression should include US1
- **US4** depends on product **frozen list** (T021)

### User Story Dependencies


| Story | Depends on                             |
| ----- | -------------------------------------- |
| US1   | Phase 2                                |
| US2   | Phase 2; benefits from US1 navigation  |
| US3   | Phase 2 + login (US1 session patterns) |
| US4   | Product list + Phase 2                 |


### Parallel Opportunities

- Phase 1: T002、T003 after T001
- Phase 2: T005、T006 in parallel with T004
- US1: T011 can parallel with T008–T010 if different owners (same files need merge discipline)
- US2: T013、T014 parallel
- US3: T018 parallel with T017
- Phase 7: T024、T025、T026 parallel

---

## Parallel Example: User Story 2

```text
Task: "T013 [P] [US2] cat pages under ygm-frontend/src/pages/user/cat-*.vue"
Task: "T014 [P] [US2] address pages under ygm-frontend/src/pages/user/address-*.vue"
```

---

## Implementation Strategy

### MVP First (US1 Only)

1. Phase 1 + Phase 2
2. Phase 3 (US1)
3. Demo and sign off SC-001 / SC-002 for orders

### Incremental Delivery

1. Add US2 → US3 → US4 per priority
2. Update `gap-matrix.md` after each story

---

## Notes

- `[P]` 表示可并行；同一文件上的任务须顺序执行  
- **P4 必须以产品冻结清单为准**；无清单前完成 T021 占位并仅做 US1–US3

