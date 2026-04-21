---
description: "Task list for 006-product-v2-app-alignment (ygm-frontend alignment)"
---

# Tasks: 约个喵 v2.0 消费者端与产品规划对齐

**Input**: Design documents from `/specs/006-product-v2-app-alignment/`  
**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [data-model.md](./data-model.md), [contracts/](./contracts/), [research.md](./research.md), [quickstart.md](./quickstart.md)

**Tests**: 规格未要求 TDD；合并前以 `ygm-frontend` 的 `pnpm run type-check` 与 [quickstart.md](./quickstart.md) 冒烟为准。

**Organization**: 按用户故事（US1–US6）分阶段，路径相对于仓库根目录 **`ygm-frontend/`** 除非另行说明。

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: 可并行（不同文件、无未完成依赖）
- **[Story]**: `US1`–`US6` 仅用于用户故事阶段任务
- 每条任务 **必须** 含可定位文件路径

---

## Phase 1: Setup（共享基线）

**Purpose**: 契约与配置对齐，避免后续实现偏离 OpenAPI/HTTP 约定。

- [x] T001 Cross-check `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` against `ygm-frontend/src/constants/apiPaths.ts` and `ygm-frontend/src/api/client.ts`; note missing endpoints in task Notes 或提交注释供联调跟踪
- [x] T002 [P] Verify `ygm-frontend/src/constants/config.ts` base URL / 超时 / 加密开关与 `specs/006-product-v2-app-alignment/contracts/client-http-contract.md` 及部署环境一致

---

## Phase 2: Foundational（阻塞项，先于各 US）

**Purpose**: 类型与展示层基础，满足 FR-002/012 与弱网可感知（SC-002）。

**⚠️ 未完成前不建议开始 US1–US6 的大规模改页面**

- [x] T003 Extend `ygm-frontend/src/types/domain.ts` and `ygm-frontend/src/types/openapi.ts`（若手工维护）以覆盖 `specs/006-product-v2-app-alignment/data-model.md` 中的订单、支付状态、应急联系人、简报等字段（以后端/OpenAPI 为准）
- [x] T004 [P] Refine `ygm-frontend/src/utils/orderDisplay.ts`（并视需要 `ygm-frontend/src/constants/orderUi.ts`）使订单状态与支付状态文案一致、可映射回调延迟场景（FR-002，Edge：支付回调失败）
- [x] T005 [P] Review `ygm-frontend/src/utils/http.ts` and `ygm-frontend/src/utils/authSession.ts` for 401 / 会话失效时敏感信息清理与重登引导（FR-012）

**Checkpoint**: 执行 `cd ygm-frontend && pnpm run type-check` 应通过（或仅含既有基线问题并在 PR 说明）

---

## Phase 3: User Story 1 — 铲屎官下单与服务可感知 (Priority: P1) 🎯 MVP

**Goal**: 完成选类型→填信息→选服务者→支付→列表/详情状态一致→完成后下一步（评价或提示）（`spec.md` US1，FR-001–003）

**Independent Test**: 单账号一笔订单，不依赖喵圈即可完成主路径（见 `spec.md` US1）

### Implementation

- [x] T006 [P] [US1] Align service type labels, pricing copy, and navigation in `ygm-frontend/src/pages/order/book.vue` with v2.0 服务类型心智（铲屎/喂猫/陪玩/综合托管/医疗陪护等，以产品冻结枚举为准）（FR-001）
- [x] T007 [P] [US1] Align validation, cat + address + time 必填与错误提示 in `ygm-frontend/src/pages/order/create.vue`（FR-003）
- [x] T008 [US1] Ensure `ygm-frontend/src/pages/order/list.vue` and `ygm-frontend/src/pages/order/detail.vue` show consistent order amount, service type, order status, and payment status（FR-002）
- [x] T009 [US1] Harden payment flow in `ygm-frontend/src/utils/wechatPay.ts` and order detail actions for retry / pending / failed user-visible outcomes（FR-002）
- [x] T010 [US1] After service completion, wire「确认完成→评价入口或明确下一步」in `ygm-frontend/src/pages/order/detail.vue`（或关联组件）（`spec.md` US1 场景 3）

**Checkpoint**: US1 可独立演示；列表/详情无金额与状态矛盾

---

## Phase 4: User Story 2 — 信任与安全 (Priority: P1)

**Goal**: 简报/异常提示、应急联系人、避雷针与等级展示符合 FR-005–007

**Independent Test**: 一单联调数据验证订单详情简报、下单应急联系人、喵洁士侧备注（`spec.md` US2）

### Implementation

- [x] T011 [P] [US2] Add or wire emergency contact fields and explanatory copy in `ygm-frontend/src/pages/order/create.vue`（或拆分子组件）when product/API 要求必填/可选（FR-006）
- [x] T012 [US2] Add「喵星云」简报区（高光/时间轴/异常标记）in `ygm-frontend/src/pages/order/detail.vue` when API returns briefing；无数据时不承诺、不展示空壳按钮（FR-005）
- [x] T013 [P] [US2] Show「避雷针」匿名备注 in `ygm-frontend/src/pages/mjs/cleaner-detail.vue` and/or 接单相关页面 when API provides notes；无数据不展示虚假信息（FR-007）
- [x] T014 [US2] Align `ygm-frontend/src/pages/mjs/level-thresholds.vue` and `ygm-frontend/src/pages/mjs/cleaner-detail.vue` 等级与权益文案与后台规则一致（FR-007）

**Checkpoint**: US2 可与 US1 独立联调验证

---

## Phase 5: User Story 3 — 喵友圈 (Priority: P2)

**Goal**: Feed/发布/详情加载、空、失败、审核态非静默（FR-004，SC-002/003）

**Independent Test**: `feed → create → detail` 互动路径（`spec.md` US3）

### Implementation

- [x] T015 [P] [US3] Harden loading / empty / error / retry in `ygm-frontend/src/pages/social/feed.vue`（FR-004，SC-002）
- [x] T016 [US3] Ensure audit rejection / failure feedback in `ygm-frontend/src/pages/social/create.vue` and `ygm-frontend/src/pages/social/detail.vue`（FR-004）
- [x] T017 [US3] Review `ygm-frontend/src/constants/social.ts` and social API wrappers under `ygm-frontend/src/api/` for non-silent error surfacing（use `ygm-frontend/src/utils/toast.ts` or existing patterns）（FR-004）

**Checkpoint**: 审核失败与网络错误用户可感知

---

## Phase 6: User Story 4 — 商城与公益粮仓 (Priority: P2)

**Goal**: 分类浏览、下单支付、公益规则可见；未就绪则无假入口（FR-008，FR-009）

**Independent Test**: 仅商城路径一单（`spec.md` US4）

### Implementation

- [x] T018 [US4] Audit `ygm-frontend/src/pages/index/index.vue` and `ygm-frontend/src/pages/mine/index.vue` for mall links; remove or replace可点击无结果的入口，改为隐藏或「即将开放」**仅当**产品允许（FR-006/009）
- [x] T019 [P] [US4] When mall API 就绪：新增 `ygm-frontend/src/pages/mall/`（类目、详情、购物车、结算等）并注册 `ygm-frontend/src/pages.json`；若尚未就绪则跳过页面注册仅保留 Phase 入口审计（FR-008）
- [x] T020 [US4] On mall checkout/order confirmation, show configurable「公益粮仓」说明区块（文案来自配置/接口）（FR-008）

**Checkpoint**: 无未说明的隐形消费提示；无空链商城 Tab

---

## Phase 7: User Story 5 — 领养、寻猫、救助地图 (Priority: P3)

**Goal**: 各模块最小闭环或显式未开放；防骗与加载态（FR-009）

**Independent Test**: 领养/寻猫/地图各一条路径（`spec.md` US5）

### Implementation

- [x] T021 [P] [US5] Add adoption list/detail pages under `ygm-frontend/src/pages/adoption/` and register in `ygm-frontend/src/pages.json` **or** gate entry from `ygm-frontend/src/pages/index/index.vue` until API ready（FR-009）
- [x] T022 [P] [US5] Add lost-cat publish + clue flows under `ygm-frontend/src/pages/lost-cat/`（或约定目录）并注册路由；未启用则不放误导 Tab（FR-009）
- [x] T023 [US5] Add rescue map page under `ygm-frontend/src/pages/rescue-map/`（或约定目录）with loading/error/empty；无后端则不放可点假入口（FR-009）

**Checkpoint**: 三模块可独立验收或一致「未开放」策略

---

## Phase 8: User Story 6 — 评价与 AI (Priority: P3)

**Goal**: 订单评价、AI 评分/助手免责与娱乐标注（FR-010/011）

**Independent Test**: 评价与 AI 分开展示（`spec.md` US6）

### Implementation

- [x] T024 [P] [US6] Review and align disclaimers /「仅供娱乐」on `ygm-frontend/src/pages/ai/score.vue`（FR-011）
- [x] T025 [US6] Implement or extend order rating UI（星级、标签、提交反馈）in `ygm-frontend/src/pages/order/detail.vue` or `ygm-frontend/src/components/`（FR-010）
- [x] T026 [US6] Add or link「猫咪助手」对话页 under `ygm-frontend/src/pages/ai/`（新 vue 文件）with medical disclaimer and hospital guidance placeholders per API（FR-011）

**Checkpoint**: 症状类与娱乐类展示口径分离

---

## Phase 9: Polish & Cross-Cutting

**Purpose**: 多端一致、契约文档更新、质量门禁

- [x] T027 [P] Compare critical copy and flows between H5 and `mp-weixin` for edited order/social pages in `ygm-frontend/src/pages/`（`spec.md` Edge：多端一致）
- [x] T028 Update `specs/006-product-v2-app-alignment/contracts/ui-modules.md` to reflect final routes and「未开放」决策（FR-014）
- [x] T029 Run `pnpm run type-check` in `ygm-frontend/` and fix issues introduced by this feature
- [ ] T030 Execute smoke checklist in `specs/006-product-v2-app-alignment/quickstart.md` on至少一种目标渠道

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1** → **Phase 2** → **Phase 3–8（按优先级或并行）** → **Phase 9**
- **Phase 2** 阻塞所有用户故事层面的页面改造（T006 起）

### User Story Dependencies

- **US1**：依赖 Phase 2；不依赖其他 US
- **US2**：依赖 Phase 2；可与 US1 并行开发，联调订单详情/下单
- **US3**：依赖 Phase 2；独立于订单闭环
- **US4–US6**：依赖 Phase 2；彼此可并行，受后端/API 可用性约束

### Parallel Opportunities

- **Phase 1**: T001 与 T002 [P]
- **Phase 2**: T004 [P] 与 T005 [P]（在 T003 定义类型后更佳）
- **US1**: T006 [P] 与 T007 [P]
- **US2**: T011 [P] 与 T013 [P]
- **US3**: T015 [P] 与部分常量审查
- **US4**: T019 [P]（若新建 mall 目录）
- **US5**: T021 [P] 与 T022 [P]
- **US6**: T024 [P] 与后续 AI 页
- **Polish**: T027 [P]

---

## Parallel Example: User Story 1

```bash
# 同时改预约页与创建页（不同文件）:
T006  ygm-frontend/src/pages/order/book.vue
T007  ygm-frontend/src/pages/order/create.vue
```

---

## Implementation Strategy

### MVP First（仅 US1 + Foundational）

1. Phase 1 + Phase 2  
2. Phase 3（T006–T010）  
3. **停止并验收**：`spec.md` US1 Independent Test + SC-001/002 抽样

### Incremental Delivery

1. Foundational 完成后：**US1 → US2**（信任）强化主交易  
2. **US3–US4**（社区与商城）并行推进  
3. **US5–US6** 按后端就绪度排期  

### Suggested MVP Scope

- **最小可演示增量**：Phase 1 + Phase 2 + **Phase 3（US1）**  
- **P1 完整**：加上 **Phase 4（US2）**

---

## Notes

- 任务含 **具体路径**；若某路径尚不存在（如 `pages/mall/`），任务已写明「API 就绪再建」或「仅审计入口」  
- **[P]** 表示不同文件、无串行依赖；若与同一文件冲突则取消并行  
- 后端未提供字段时，前端 **禁止** 假数据冒充（FR-007/014）

---

## Task Summary

| 阶段 | 任务 ID | 数量 |
|------|-----------|------|
| Setup | T001–T002 | 2 |
| Foundational | T003–T005 | 3 |
| US1 | T006–T010 | 5 |
| US2 | T011–T014 | 4 |
| US3 | T015–T017 | 3 |
| US4 | T018–T020 | 3 |
| US5 | T021–T023 | 3 |
| US6 | T024–T026 | 3 |
| Polish | T027–T030 | 4 |
| **Total** | **T001–T030** | **30**（已完成 **29**，人工冒烟 **T030** 待本地渠道执行） |

**Parallel tasks marked [P]**: T002, T004, T005, T006, T007, T011, T013, T015, T019, T021, T022, T024, T027（以无文件冲突为前提）
