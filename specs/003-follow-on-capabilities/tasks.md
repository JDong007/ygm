---
description: "Task list for 003-follow-on-capabilities implementation"
---

# Tasks: 平台后续能力（003-follow-on-capabilities）

**Input**: Design documents from `/Users/huangjingdong/Desktop/oneself/study/ygm/code/ygm/specs/003-follow-on-capabilities/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/](./contracts/)

**Tests**: Spec 未要求 TDD；本列表 **不含** 独立测试任务（可按需要后续追加）。

**Organization**: 按 user story（US1–US6）分阶段，便于独立交付与验收。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行（不同文件、无未完成依赖）
- **[Story]**: 仅用户故事阶段任务使用 `[US1]`…`[US6]`
- 描述中必须含 **可操作的仓库路径**

## Path Conventions（本仓库）

- 业务服务：`ygm-modules/ygm-*`
- 契约副本：`ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/`
- 网关 / Nacos：`script/config/nacos/`
- 可执行 DDL：`script/sql/update/`
- 根构建：`pom.xml`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 迁移脚本、契约副本与网关骨架对齐，避免实现期漂移。

- [x] T001 Copy `specs/003-follow-on-capabilities/contracts/sql-schema-follow-on.sql` to `script/sql/update/update_003_follow_on_capabilities.sql` and verify idempotent `CREATE TABLE IF NOT EXISTS` matches specs line-for-line
- [x] T002 [P] Add `specs/003-follow-on-capabilities/contracts/openapi-app-follow-on.yaml` copy at `ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/openapi-app-follow-on.yaml`
- [x] T003 Extend `script/check_cat_care_contracts.sh` to `diff` the follow-on OpenAPI specs vs contract-tools copy (same pattern as 001 OpenAPI); document new check in `specs/003-follow-on-capabilities/quickstart.md`
- [x] T004 Add gateway route stubs for follow-on API prefixes in `script/config/nacos/ygm-gateway.yml` (e.g. `order/dispute`, `lost-cat`, `ai`, `welfare`, `mall`, `insight` paths as per `contracts/openapi-app-follow-on.yaml`)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 各故事共用的表映射、依赖声明与跨服务接线前准备。

**⚠️ CRITICAL**: User story 实现前必须完成本阶段（或按任务说明解除阻塞）。

- [x] T005 [P] Add MyBatis-Plus entity + `@TableName` classes for `ygm_order_dispute` and `ygm_order_dispute_event` under `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/`
- [x] T006 [P] Add Mapper interfaces for dispute tables under `ygm-modules/ygm-order/src/main/java/com/ygm/order/mapper/` and XML under `ygm-modules/ygm-order/src/main/resources/mapper/` (基类 CRUD，无需 XML)
- [x] T007 [P] Add entity + mapper for `ygm_lost_cat_match_candidate` under `ygm-modules/ygm-social/src/main/java/com/ygm/social/` (package `domain` / `mapper`) with XML in `ygm-modules/ygm-social/src/main/resources/mapper/`
- [x] T008 [P] Add entity + mapper for `ygm_tnr_activity` and `ygm_tnr_signup` under `ygm-modules/ygm-social/` with XML mappers
- [x] T009 Register new mapper scan / MyBatis includes in `ygm-modules/ygm-order` and `ygm-modules/ygm-social` Spring configs if required (`MapperScan` or existing pattern)
- [x] T010 Add `ygm-modules/ygm-pay` ↔ `ygm-modules/ygm-order` integration hook contract: extend or add Dubbo/API interface in `ygm-api/ygm-api-pay/src/main/java/com/ygm/pay/api/` for **refund status query** used by dispute display (method names align with existing `RemoteOrderPayService` pattern)
- [x] T011 Implement pay-side stub or adapter implementation in `ygm-modules/ygm-pay/src/main/java/com/ygm/pay/dubbo/` to expose refund aggregate fields needed by order dispute UI contract
- [x] T012 Run Maven compile for affected modules: `mvn -pl ygm-modules/ygm-order,ygm-modules/ygm-social,ygm-modules/ygm-pay,ygm-api/ygm-api-pay -am compile -q` from repo root and fix wiring errors

**Checkpoint**: 增量表可持久化、支付侧可被查、构建通过 — 用户故事实现可启动。

---

## Phase 3: User Story 1 — 服务后与订单相关的信任与诉求处理 (Priority: P1) 🎯 MVP

**Goal**: 铲屎官/喵洁士对已完成服务订单发起诉求、看阶段、看退款展示（与支付渠道时效文案一致）。

**Independent Test**: 仅依赖已完成服务订单与双方账号：创建诉求 → 对方可见摘要 → 退款状态字段与 `ygm_order` / `ygm_pay_record` 一致。

### Implementation for User Story 1

- [x] T013 [US1] Implement `IOrderDisputeService` + impl in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/` (create dispute, append `ygm_order_dispute_event`, validate participants vs `ygm_order.user_id` / `ygm_order.mjs_id`)
- [x] T014 [US1] Add `OrderDisputeController` (REST) under `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/` exposing `POST /{id}/disputes` and `GET /{id}/disputes/current`（网关：`/order/.../disputes`，与既有 `OrderController` 无前缀 `/orders` 风格一致）
- [x] T015 [US1] Implement dispute status machine constants and transitions in `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/enums/OrderDisputeStatus.java` (no invalid transitions from `resolved`)
- [x] T016 [P] [US1] Add Sa-Token permission checks on dispute endpoints mirroring `OrderController` patterns in `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/OrderController.java`
- [x] T017 [US1] Integrate refund visibility: call `ygm-pay` Remote from `ygm-order` service layer to populate `refund_status` display DTOs in `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/vo/`
- [x] T018 [US1] Merge dispute + refund fields into HTTP responses; add user-facing copy for **非即时到账** in VO builder or response advice under `ygm-modules/ygm-order/`
- [x] T019 [US1] Append dispute paths to runtime OpenAPI: merge into `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` or keep follow-on file in sync and update `ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/openapi-app-follow-on.yaml` paths to match actual `@RequestMapping`

**Checkpoint**: US1 可独立演示与验收。

---

## Phase 4: User Story 2 — 寻猫启示与线索匹配 (Priority: P2)

**Goal**: 线索提交、通知、候选匹配入库与人审状态；不宣称「已找回」除非发布者确认。

**Independent Test**: 不依赖新服务单：发布启示 → 提交线索 → 写入候选 → 发布者标记疑似/排除 → 关闭。

### Implementation for User Story 2

- [x] T020 [P] [US2] Add service `ILostCatService` + `LostCatServiceImpl` in `ygm-modules/ygm-social/src/main/java/com/ygm/social/service/` for CRUD on `ygm_lost_cat` / `ygm_lost_cat_clue`
- [x] T021 [US2] Add `LostCatController` under `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/`：`POST /`、`GET /{id}`、`POST /{id}/clues`、`GET /{id}/match-candidates`、`PATCH /{id}/match-candidates/{candidateId}`、`POST /{id}/close`（网关 `/lost-cats/**` StripPrefix=1 后）
- [x] T022 [US2] Implement match pipeline stub: write `ygm_lost_cat_match_candidate` from clue/notice pair with `score` / `confidence_label` in `ygm-modules/ygm-social/src/main/java/com/ygm/social/service/impl/LostCatServiceImpl.java`
- [x] T023 [P] [US2] Hook `ygm_notification` via `YgmNotificationMapper` in `LostCatServiceImpl` for new clue events（非本人线索时通知发布者）
- [x] T024 [US2] Enforce publisher-only actions for human_status updates on candidates in service layer
- [x] T025 [US2] Align OpenAPI paths with implementation and refresh `openapi-app-follow-on.yaml` copies

**Checkpoint**: US1 + US2 并行产品增量互不破坏。

---

## Phase 5: User Story 3 — 猫咪助手咨询 (Priority: P3)

**Goal**: 多轮会话、非医疗边界、`visit_level` 写入 `ygm_ai_message`。

**Independent Test**: 仅会话 API：提问 → AI 回复带建议列表；急性症状请求用药 → 无剂量。

### Implementation for User Story 3

- [x] T026 [US3] Add or extend chat REST in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/controller/CatAssistantController.java` using `AiSessionMapper` / `AiMessageMapper`
- [x] T027 [US3] Implement `CatAssistantServiceImpl` with Spring AI `ChatModel` + 系统提示（禁止诊断/剂量、引导就医）in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/service/impl/CatAssistantServiceImpl.java`
- [x] T028 [P] [US3] Persist `visit_level` on AI 消息行 `ygm_ai_message` in `com.ygm.ai.domain.AiMessage`
- [x] T029 [US3] Daily cap：`AiBizConfigKeys.AI_ASSISTANT_DAILY_CAP` + `SysConfigRowMapper` + `script/sql/update/alter_ygm_sys_config_ai_assistant.sql`

**Checkpoint**: 助手可独立联调。

---

## Phase 6: User Story 4 — 流浪猫投喂点与救助信息地图 (Priority: P4)

**Goal**: 列表/附近查询、投喂点上报、TNR 活动报名可查。

**Independent Test**: 地图可查询 → 上报新点 → 创建活动 → 用户报名 → 「我的」状态可查。

### Implementation for User Story 4

- [x] T030 [US4] Implement `FeedingPointController` queries against `ygm_feeding_point` in `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/` (`GET /feeding-points/nearby` contract)
- [x] T031 [P] [US4] Implement create/update feeding point submission flow with moderation status fields as per existing columns
- [x] T032 [US4] Implement `TnrActivityController` + service for `ygm_tnr_activity` / `ygm_tnr_signup` under `ygm-modules/ygm-social/`
- [x] T033 [US4] Add user listing endpoint for signups (e.g. under user profile API in `ygm-modules/ygm-user/` or social) referenced by quickstart
- [x] T034 [US4] Update gateway & OpenAPI for welfare-map tags

**Checkpoint**: 地图+报名故事独立验收。

---

## Phase 7: User Story 5 — 猫咪商城购物与履约 (Priority: P5)

**Goal**: 商品列表/SKU、购物车、`ygm_mall_order` 下单、对接已有支付模块、物流状态展示。

**Independent Test**: 无服务订单即可完成下单 → 支付回调 → 订单可跟踪。

### Implementation for User Story 5

- [x] T035 [US5] Create Maven module `ygm-modules/ygm-mall/pom.xml`, add module to `ygm-modules/pom.xml` and dependency management in root `pom.xml` if required
- [x] T036 [P] [US5] Scaffold package `com.ygm.mall` with Spring Boot main class pattern mirroring `ygm-order` in `ygm-modules/ygm-mall/src/main/java/com/ygm/mall/`
- [x] T037 [P] [US5] Add MyBatis entities/mappers for `ygm_mall_product`, `ygm_mall_sku`, `ygm_mall_cart`, `ygm_mall_order`, `ygm_mall_order_item` under `ygm-modules/ygm-mall/src/main/java/com/ygm/mall/`
- [x] T038 [US5] Implement `MallProductController` + `MallCartController` + `MallOrderController` under `ygm-modules/ygm-mall/src/main/java/com/ygm/mall/controller/`
- [x] T039 [US5] Reuse prepay flow: integrate `com.ygm.pay.api` from `ygm-api-pay` in mall order service `ygm-modules/ygm-mall/src/main/java/com/ygm/mall/service/` (mirror order module prepay pattern)
- [x] T040 [US5] Implement `GET /mall/orders/{id}/logistics` returning trackable status fields (carrier + tracking ref or structured nodes)
- [x] T041 [US5] Support at least one sale mode: **group buy** (`ygm_mall_product.is_group_buy`) with deadline handling job in `ygm-modules/ygm-job/` or SnailJob config under `ygm-modules/ygm-job/src/main/java/`
- [x] T042 [US5] Register Nacos config `script/config/nacos/ygm-mall.yml` and bootstrap references consistent with other services

**Checkpoint**: 商城路径可端到端演示（依赖 T035 模块骨架）。

---

## Phase 8: User Story 6 — 服务过程亮点与异常摘要（喵星云）(Priority: P6)

**Goal**: `ygm_order_video.ai_processed` 异步管线、写入/更新 `ygm_ai_report`、监护人只读查询与无录像降级。

**Independent Test**: 有视频样本订单生成报告；无视频返回友好原因。

### Implementation for User Story 6

- [x] T043 [US6] Add async worker in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/job/` or SnailJob handler to process `ygm_order_video` where `ai_processed` = 0
- [x] T044 [US6] Implement report writer setting `ygm_ai_report` JSON fields (`highlight_moments`, `abnormal_alerts`, counters) from `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/service/`
- [x] T045 [US6] Add `GET /order/{id}/service-insight`（网关 `/order/**`）in `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/` delegating to report + video state
- [x] T046 [US6] Map error states: no video / processing / failed with explicit message constants in `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/vo/` or shared enums

**Checkpoint**: 六条故事均具备独立验收路径。

---

## Phase 9: Polish & Cross-Cutting Concerns

**Purpose**: 文档、契约 CI、多故事一致错误体与安全。

- [x] T047 [P] Sync `specs/001-cat-care-platform/contracts/sql-schema.sql` **or** document that `update_003_follow_on_capabilities.sql` must run after core — update `specs/003-follow-on-capabilities/data-model.md` with final migration file name
- [x] T048 Run `script/check_cat_care_contracts.sh` and `script/ci_cat_care_verify.sh` (if present) from repo root; fix diffs or extend `ci_cat_care_verify.sh` `-pl` list for `ygm-mall` when added
- [x] T049 [P] Add structured logging keys for dispute and mall flows in respective modules under `service/impl` classes
- [x] T050 Review Sa-Token `@SaIgnore` usage only for true public routes; ensure dispute/mall endpoints require login per gateway security config

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)** → **Phase 2 (Foundational)** → **Phases 3–8 (US1–US6)** → **Phase 9 (Polish)**
- **US5 (Phase 7)** depends on **T035–T036** (new `ygm-mall` module）— 可与 US1–4 **代码并行** 但集成环境需单独起服务

### User Story Dependencies

| Story | 依赖 |
|--------|------|
| US1 | Phase 2 完成 |
| US2 | Phase 2；可选依赖 US1 仅当有订单关联通知 template |
| US3 | Phase 2（AI 表已存在） |
| US4 | Phase 2 |
| US5 | Phase 2 + 模块骨架 T035–T036 |
| US6 | Phase 2；与 US1 共享订单上下文但 **可最后单独上线** |

### Within Each User Story

- Domain/service → controller → OpenAPI 对齐 → checkpoint

---

## Parallel Opportunities

- **Phase 1**: T002 与 T001 可并行（不同文件）
- **Phase 2**: T005–T008 可并行（不同 domain 包）
- **Phase 3**: T016 与 T013 部分并行（不同层文件需注意接口先定义）
- **Phase 7 (US5)**: T037 实体与 T036 脚手架可并行于不同开发者
- **多故事**: US2/US3/US4 在 Phase 2 完成后可由不同成员并行推进

### Parallel Example: User Story 1

```bash
# 不同文件同时开工（先约定 VO/DTO 包名）:
# → T013 service 与 T016 权限切面（若拆文件）可部分重叠
# → T016 Controller 安全与 T015 status enums 可并行
```

### Parallel Example: Foundational

```bash
# T005 + T007 + T008 可同时写 domain/mapper（不同表）
```

---

## Implementation Strategy

### MVP First（仅 US1）

1. Phase 1 → Phase 2 → Phase 3（US1）→ 停止并验收 SC-001 相关行为

### Incremental Delivery

1. Setup + Foundational  
2. US1 → 部署/演示  
3. US2 → … US6  
4. Polish

### Suggested MVP scope

- **Minimum**: Phase 1 + 2 + **User Story 1（Phase 3）**

---

## Notes

- 任务含 **具体路径**；若仓库中尚不存在某包（如 `ygm-mall`），以 **T035/T036** 为先决条件。  
- 与 **001** 的 `openapi-app-cat-care.yaml` 合并策略由团队选择：**单文件合并** 或 **follow-on 双文件**；无论哪种，`check_cat_care_contracts.sh` 必须覆盖（T003）。  
- `[P]` 只用于真正无文件冲突的并行；同一 `Controller` 内多方法可不分 [P]。

## Task counts

| 范围 | 任务数 |
|------|--------|
| Phase 1 | 4 |
| Phase 2 | 8 |
| US1 | 7 |
| US2 | 6 |
| US3 | 4 |
| US4 | 5 |
| US5 | 8 |
| US6 | 4 |
| Phase 9 | 4 |
| **Total** | **50** |

| User Story | 任务数（含模块创建） |
|------------|------------------------|
| US1 | 7 |
| US2 | 6 |
| US3 | 4 |
| US4 | 5 |
| US5 | 8（含 T035–T042；T035–T036 无 Story 标签） |
| US6 | 4 |

**Format validation**: 全部 50 条均为 `- [ ] Tnnn ...` 且含文件路径；User Story 阶段任务（Phase 3–8）均含 `[USn]` 标签。
