---

description: "Task list for 约个喵猫咪服务平台 (001-cat-care-platform)"

---

# Tasks: 约个喵猫咪服务平台

**Input**: Design documents from `/Users/huangjingdong/Desktop/oneself/study/ygm/code/ygm/specs/001-cat-care-platform/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Not requested in spec.md as mandatory TDD for this task list; omit dedicated test phases. Add tests when implementing if team adopts test-first per constitution.

**Scope** (see `spec.md` §Scope): **App-facing APIs only**—no management-console features in this repo, no `sys_menu` / role-menu seed SQL, **no front-end pages**.

**Physical schema**: MySQL database `ygm_cat_care`; all business tables use the **`ygm_*` prefix** per `specs/001-cat-care-platform/contracts/sql-schema.sql` and `data-model.md`. MyBatis entities use `@TableName("ygm_...")` matching those tables.

**Java naming** (see `plan.md` §Source Code): new domain types, controllers, services, and mappers use the **`Ygm*` prefix** (e.g. `YgmOrder`, `YgmCleanerProfileController`). Existing `ygm-user` types such as `User.java` / `UserController.java` may remain until a dedicated rename pass.

**Organization**: Tasks are grouped by user story so each story can be implemented and validated independently.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no blocking dependencies)
- **[Story]**: User story label (US1, US2, US3) — only on user-story phase tasks
- Every task includes a concrete file or directory path

## Path Conventions (from plan.md)

- Backend modules: `ygm-modules/ygm-user/`, new modules `ygm-mjs/`, `ygm-order/`, `ygm-pay/`, `ygm-social/`, `ygm-ai/`；共享封装 `ygm-common/ygm-common-pay/`、`ygm-api/ygm-api-pay/`
- Java package base: `com.ygm.*`
- SQL: `script/sql/update/` for incremental migrations; canonical DDL `specs/001-cat-care-platform/contracts/sql-schema.sql`
- Nacos: `config/nacos/` (create if missing)

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Maven modules, SQL baseline, gateway/Nacos wiring for new services

- [x] T001 Register new modules `ygm-mjs` and `ygm-order` in `ygm-modules/pom.xml` and ensure they build from repository root `pom.xml`
- [x] T002 [P] Create Spring Boot module skeleton `ygm-modules/ygm-mjs/` with `pom.xml`, `src/main/java/com/ygm/mjs/YgmMjsApplication.java`, and `src/main/resources/application.yml`
- [x] T003 [P] Create Spring Boot module skeleton `ygm-modules/ygm-order/` with `pom.xml`, `src/main/java/com/ygm/order/YgmOrderApplication.java`, and `src/main/resources/application.yml`
- [x] T004 Promote `specs/001-cat-care-platform/contracts/sql-schema.sql` into an executable incremental script under `script/sql/update/update_cat_care_ygm_core.sql` and document execution order in `specs/001-cat-care-platform/quickstart.md` §数据库初始化
- [x] T005 [P] Add Nacos-ready configs `config/nacos/ygm-mjs.yml` and `config/nacos/ygm-order.yml` (datasource, Redis, Dubbo placeholders per `research.md`)
- [x] T006 Expose new services through gateway by adding route definitions in Nacos-imported gateway config (e.g. extend `config/nacos/ygm-gateway.yml` or the project’s equivalent) so `/mjs/**` and `/order/**` forward to `ygm-mjs` and `ygm-order`
- [x] T007 Add `ygm-mjs` and `ygm-order` to local run documentation in `specs/001-cat-care-platform/quickstart.md` (startup order after `ygm-gateway` and `ygm-user`)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Shared persistence and domain pieces that all user stories depend on; complete before US1–US3 feature work

**⚠️ CRITICAL**: No user story implementation should merge until this phase is done

- [x] T008 Confirm `data-model.md` and `contracts/sql-schema.sql` list the same `ygm_*` logical model; fix any drift in `specs/001-cat-care-platform/data-model.md` only (SQL file is DDL source of truth)
- [x] T009 Add MyBatis-Plus base configuration and datasource package scanning for `com.ygm.mjs` in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/config/MybatisPlusConfig.java`
- [x] T010 Add MyBatis-Plus base configuration for `com.ygm.order` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/config/MybatisPlusConfig.java`
- [x] T011 [P] Implement `@TableName("ygm_cleaner_profile")` entity + `YgmCleanerProfileMapper` in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/domain/YgmCleanerProfile.java` and `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/mapper/YgmCleanerProfileMapper.java`
- [x] T012 [P] Implement `@TableName("ygm_cleaner_area")` entity + `YgmCleanerAreaMapper` in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/domain/YgmCleanerArea.java` and `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/mapper/YgmCleanerAreaMapper.java`
- [x] T013 [P] Implement `@TableName("ygm_order")` entity + `YgmOrderMapper` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/YgmOrder.java` and `ygm-modules/ygm-order/src/main/java/com/ygm/order/mapper/YgmOrderMapper.java`
- [x] T014 [P] Implement `@TableName("ygm_cat_profile")` and `@TableName("ygm_user_address")` entities + mappers in `ygm-modules/ygm-user/src/main/java/com/ygm/user/domain/` and `ygm-modules/ygm-user/src/main/java/com/ygm/user/mapper/` (e.g. `YgmCatProfile.java`, `YgmUserAddress.java`)
- [x] T015 Define shared order status and type enums in `ygm-modules/ygm-order/src/main/java/com/ygm/order/domain/enums/YgmOrderStatus.java` and `YgmOrderType.java` matching `data-model.md` “订单状态” and `contracts/sql-schema.sql` column comments on `ygm_order`
- [x] T016 Add **app API** permission string constants (e.g. `cat:order:create`) in `ygm-modules/ygm-order/src/main/java/com/ygm/order/constants/AppApiPermissions.java` (and sibling modules as needed) and use `@SaCheckPermission` / `@SaCheckLogin` only for **客户端接口**；**不要**在本仓库维护 `sys_menu`、`sys_role` 种子或管理端 CRUD
- [x] T017 Implement centralized exception handling for `ygm-mjs` and `ygm-order` REST APIs in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/controller/advice/GlobalExceptionHandler.java` and `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/advice/GlobalExceptionHandler.java` (match existing `ygm-user` style)
- [x] T018 Add structured logging configuration for new modules in `ygm-modules/ygm-mjs/src/main/resources/logback-plus.xml` and `ygm-modules/ygm-order/src/main/resources/logback-plus.xml`（与 `application-common.yml` 中 `logging.config` 约定一致）
- [x] T019 Wire Dubbo or REST client stubs for cross-module calls: from `ygm-order` to `ygm-mjs` for cleaner validation in `ygm-modules/ygm-order/src/main/java/com/ygm/order/client/YgmCleanerClient.java` (interface only if RPC not ready)

**Checkpoint**: Database scripts apply cleanly; new modules start and register; mappers load without errors

---

## Phase 3: User Story 1 — 喵洁士接单服务 (Priority: P1) 🎯 MVP

**Goal**: 铲屎官发布需求 → 展示可接单喵洁士 → 接单 → 服务过程记录 → 确认/支付闭环（支付可先对接占位接口）

**Independent Test**: 创建订单 → 列表出现待分配/待服务 → 喵洁士接单 → 上传服务记录 → 订单完成态可演示（与 `spec.md` 验收场景一致）

### Implementation for User Story 1

- [x] T020 [US1] Extend `ygm-modules/ygm-user/src/main/java/com/ygm/user/domain/User.java` (or BO/VO + mapping) for `user_type` 铲屎官/喵洁士 aligned with `ygm_user.user_type` in `contracts/sql-schema.sql`
- [x] T021 [P] [US1] Add `YgmCatProfileController` CRUD in `ygm-modules/ygm-user/src/main/java/com/ygm/user/controller/YgmCatProfileController.java` backed by `IYgmCatProfileService` for table `ygm_cat_profile`
- [x] T022 [P] [US1] Add `YgmUserAddressController` CRUD in `ygm-modules/ygm-user/src/main/java/com/ygm/user/controller/YgmUserAddressController.java` for table `ygm_user_address` (service location for orders)
- [x] T023 [US1] Implement `IYgmCatProfileService` / `YgmCatProfileServiceImpl` in `ygm-modules/ygm-user/src/main/java/com/ygm/user/service/impl/YgmCatProfileServiceImpl.java` and `IYgmUserAddressService` / `YgmUserAddressServiceImpl` in `ygm-modules/ygm-user/src/main/java/com/ygm/user/service/impl/YgmUserAddressServiceImpl.java`
- [x] T024 [US1] Add MyBatis XML `ygm-modules/ygm-user/src/main/resources/mapper/YgmCatProfileMapper.xml` for queries used when composing `ygm_order.cat_info`
- [x] T025 [US1] Implement `YgmCleanerProfileController` read/update in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/controller/YgmCleanerProfileController.java` for `ygm_cleaner_profile` (verified 喵洁士)
- [x] T026 [US1] Expose read-only「喵洁士等级说明」from `ygm_sys_config` key `mjs_level_thresholds` via `YgmCleanerLevelController` in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/controller/YgmCleanerLevelController.java`
- [x] T027 [P] [US1] Implement `YgmCleanerSchedule` entity, `YgmCleanerScheduleMapper`, and `YgmCleanerScheduleController` in `ygm-modules/ygm-mjs/src/main/java/com/ygm/mjs/` for table `ygm_cleaner_schedule`
- [x] T028 [US1] Implement order creation API `YgmOrderController.create` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/YgmOrderController.java` with validation (time window, `address_id`, `cat_info` JSON) writing to `ygm_order`
- [x] T029 [US1] Implement `IYgmOrderService.submitOrder` with initial `status = 0`（待分配）in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/impl/YgmOrderServiceImpl.java`
- [x] T030 [US1] Implement “可接单喵洁士列表” query in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/impl/YgmOrderServiceImpl.java`（`YgmOrderMapper.xml`：`ygm_cleaner_profile` + 可选 `city` 时 `EXISTS ygm_cleaner_area`；排班 `ygm_cleaner_schedule` 后续可并入条件）
- [x] T031 [US1] Implement accept-order transition on `ygm_order` (e.g. status → 1 待服务) in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/impl/YgmOrderServiceImpl.java` with optimistic lock on `ygm_order.id`
- [x] T032 [P] [US1] Add `YgmOrderRecord` entity, `YgmOrderRecordMapper`, `YgmOrderRecordController` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/` for table `ygm_order_record`
- [x] T033 [P] [US1] Add `YgmOrderVideo` entity and `YgmOrderVideoController` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/controller/YgmOrderVideoController.java` for table `ygm_order_video` with OSS URL registration (reuse `ygm-resource` or shared upload API)
- [x] T034 [US1] Implement order completion + `pay_status` / `complete_time` on `ygm_order` in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/impl/YgmOrderServiceImpl.java` (payment integration stub OK)
- [x] T035 [US1] Add `YgmEvaluation` mapper skeleton and post-complete hook toward mutual `ygm_evaluation` rows in `ygm-modules/ygm-order/src/main/java/com/ygm/order/service/impl/YgmOrderServiceImpl.java` (notification stub OK)

**Checkpoint**: US1 acceptance scenarios 1–3 from `specs/001-cat-care-platform/spec.md` are demonstrable via API

---

## Phase 4: User Story 2 — 喵友圈社交互动 (Priority: P2)

**Goal**: 发布图文动态、时间线、点赞、评论、关注

**Independent Test**: 发帖 → 出现在列表 → 点赞/评论计数变化 → 关注关系可查

### Implementation for User Story 2

- [x] T036 [US2] Register module `ygm-social` in `ygm-modules/pom.xml` and create `ygm-modules/ygm-social/src/main/java/com/ygm/social/YgmSocialApplication.java` with `application.yml`
- [x] T037 [P] [US2] Add delta DDL only if needed: `ygm_like`, `ygm_comment`, `ygm_follow`, `ygm_topic`, `ygm_moment` in `script/sql/update/update_cat_care_social.sql` when not already applied from `contracts/sql-schema.sql`
- [x] T038 [P] [US2] Implement `YgmMoment` entity + `YgmMomentMapper` with `@TableName("ygm_moment")` under `ygm-modules/ygm-social/src/main/java/com/ygm/social/domain/` and `mapper/`
- [x] T039 [P] [US2] Implement entities + mappers for `ygm_topic`, `ygm_like`, `ygm_comment`, `ygm_follow` under `ygm-modules/ygm-social/src/main/java/com/ygm/social/` (e.g. `YgmTopic`, `YgmLike`, `YgmComment`, `YgmFollow` and matching `Ygm*Mapper` interfaces)
- [x] T040 [US2] Implement `YgmMomentController` publish and feed list in `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/YgmMomentController.java` (optional Redis counters per `research.md`)
- [x] T041 [US2] Implement `YgmLikeController` idempotent like/unlike in `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/YgmLikeController.java` updating `ygm_moment.like_count`
- [x] T042 [US2] Implement `YgmCommentController` with `parent_id` tree in `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/YgmCommentController.java`
- [x] T043 [US2] Implement `YgmFollowController` using `ygm_follow.follow_type` in `ygm-modules/ygm-social/src/main/java/com/ygm/social/controller/YgmFollowController.java`
- [x] T044 [US2] Add Nacos + gateway routes for `ygm-social` in `config/nacos/ygm-social.yml` and gateway config; document port in `specs/001-cat-care-platform/quickstart.md`

**Checkpoint**: US2 acceptance scenarios in `spec.md` verifiable without US3

---

## Phase 5: User Story 3 — AI猫咪评分游戏 (Priority: P3)

**Goal**: 上传猫图 → 四维度评分 → 报告卡片 URL → 可选双猫对比

**Independent Test**: 提交图片 URL → 返回分数与 `report_card_url` → 对比接口返回胜负文案

### Implementation for User Story 3

- [x] T045 [US3] Register module `ygm-ai` in `ygm-modules/pom.xml` and create `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/YgmAiApplication.java`
- [x] T046 [US3] Ensure `ygm_ai_score` exists per `contracts/sql-schema.sql`; add `script/sql/update/update_cat_care_ai_score.sql` only as delta if the main script was not applied to the target database
- [x] T047 [P] [US3] Implement `YgmAiScore` entity + `YgmAiScoreMapper` with `@TableName("ygm_ai_score")` in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/domain/` and `mapper/`
- [x] T048 [US3] Implement `YgmCatScoreController.score` in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/controller/YgmCatScoreController.java` delegating to `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/service/impl/YgmCatScoreServiceImpl.java` (HTTP client to external vision API per `research.md`)
- [x] T049 [US3] Implement report card URL generation in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/service/impl/YgmReportCardServiceImpl.java` (template + OSS upload)
- [x] T050 [US3] Implement compare-two-cats endpoint in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/controller/YgmCatScoreController.java` persisting `compare_result` on `ygm_ai_score`
- [x] T051 [US3] Optional leaderboard: stub job in `ygm-modules/ygm-ai/src/main/java/com/ygm/ai/job/YgmRankingRefreshJob.java` (SnailJob/`ygm-job` if available); persistent rank table not in current SQL—defer or add migration separately

**Checkpoint**: US3 acceptance scenarios in `spec.md` covered by API behavior

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Security, observability, docs, and quickstart validation

- [x] T052 [P] Implement AES helpers for `ygm_user_auth.id_card` / `ygm_user_address.door_pwd` per `data-model.md` in `ygm-modules/ygm-user/src/main/java/com/ygm/user/utils/YgmCryptoUtils.java` (or shared `ygm-common`)
- [x] T053 Add API versioning prefix `/api/v1/` on new `Ygm*` controllers or gateway strip prefix in `ygm-gateway` config per `plan.md`
- [x] T054 [P] Add Swagger/OpenAPI groups for new modules using existing `ygm-common-doc` pattern in each `*Application.java`
- [x] T055 Run through manual scenarios in `specs/001-cat-care-platform/quickstart.md` §验证服务启动 and fix gaps
- [x] T056 Confirm `ygm_sys_config` keys in `specs/001-cat-care-platform/contracts/sql-schema.sql` match any runtime config readers in code; **不要**在本仓库维护 `sys_*` 等管理端元数据表
- [x] T057 Document environment variables for third-party AI keys in `specs/001-cat-care-platform/research.md` deployment section (no secrets committed)
- [x] T058 OpenAPI 契约：`specs/.../openapi-app-cat-care.yaml` 与 `ygm-cat-care-contract-tools` 内 classpath 副本保持逐字一致；约个喵模块契约测试通过 `swagger-request-validator` 严格校验；路径解析复用 `OpenApiContractAssertions.pathForContract`
- [x] T059 增加 `script/check_cat_care_contracts.sh`（OpenAPI 双份 + DDL 与 specs 逐字一致）；`quickstart.md` 契约测试节说明用法
- [x] T060 GitHub Actions：`.github/workflows/cat-care-contracts.yml` 每次 push/PR 跑一致性脚本与约个喵相关 `mvn test`（可 workflow_dispatch）；`quickstart.md` 契约测试节注明 CI
- [x] T061 `script/ci_cat_care_verify.sh` 聚合契约检查与 `mvn test`，供本地与 GitHub Actions 共用，避免重复维护 `-pl` 列表
- [x] T062 `.github/dependabot.yml` 每周检查 `github-actions` 版本；`quickstart` 契约测试节一句说明
- [x] T063 契约 CI 失败时 `actions/upload-artifact` 收集 `**/target/surefire-reports/`；工作流 `permissions.actions: write`
- [x] T064 OpenAPI 补充 `GET /user/cat/profiles/{id}`、`GET /cat-profiles/snapshots` 与 `RYgmCatProfile`；契约测试覆盖
- [x] T065 OpenAPI 补充 `GET /user/address/{id}` 与 `RYgmUserAddress`；契约测试覆盖
- [x] T066 OpenAPI 补充 `GET /orders/{id}/available-cleaners`、`POST /orders/{id}/accept`、`POST /orders/{id}/complete`（`YgmOrderAcceptRequest`、`RVoid`）；契约断言与 `YgmOrderControllerContractTest` 覆盖
- [x] T067 契约 CI/本地脚本显式 `-DskipTests=false`（根 `pom.xml` 默认 `skipTests=true`）；约个喵 `*ContractTest` 标注 `@Tag("dev")` 以匹配 Surefire `groups`；OpenAPI 补全 `200` 的 `description` 与 `YgmOrderCreateRequest` 可空字段；`YgmCleanerLevelController` 使用 `R.ok(msg, data)`；`ygm-user` 契约测试提供测试侧日志/Nacos 关闭与 Dubbo/Mapper MockBean

---

## Phase 7: 支付与预约增强（US1 闭环后增量）

**Purpose**：真实微信 / 支付宝预下单与异步通知、预约流程选人间详情与预下单 API；与本仓库 `ygm-pay`、`ygm-common-pay`、`ygm-api-pay` 对齐。

- [x] T068 注册模块 `ygm-common-pay`、`ygm-api-pay`、`ygm-modules/ygm-pay` 于 `ygm-common/pom.xml`、`ygm-api/pom.xml`、`ygm-modules/pom.xml`；根 `pom.xml` 管理 `alipay-sdk-java`、`wechatpay-java` 版本
- [x] T069 [P] `ygm-common-pay`：`com.ygm.common.pay.alipay.YgmAlipayAppClient`、`com.ygm.common.pay.wechat.YgmWechatJsapiClient` 封装官方 SDK
- [x] T070 `ygm-api-pay`：`RemotePayService`、`RemoteOrderPayService` 与 `PayPrepayRequest` / `PayPrepayResult`；`ygm-order` 实现 `RemoteOrderPayServiceImpl`，`ygm-pay` 实现 `RemotePayServiceImpl`
- [x] T071 `script/sql/update/alter_ygm_pay_record.sql` 创建 `ygm_pay_record`；Nacos `script/config/nacos/ygm-pay.yml`；网关 `/pay/**`、`/api/v1/pay/**` 与安全白名单 `/pay/notify/**`
- [x] T072 [US1] 订单：`GET /order/{id}/available-cleaners/{cleanerProfileId}`、`POST /order/{id}/pay/prepay`；完成订单前校验实付金额已支付；OpenAPI 与 `ygm-cat-care-contract-tools` 副本同步
- [x] T073 `script/ci_cat_care_verify.sh` 纳入 `ygm-modules/ygm-pay` 编译；`quickstart.md`、`research.md` 补充支付服务启动与配置说明
- [x] T074 `contracts/sql-schema.sql` 与 `script/sql/update/update_cat_care_ygm_core.sql` 逐字一致（补齐 `user_type` 迁移说明注释、`ygm_moment.media_oss_ids`）；`script/check_cat_care_contracts.sh` 通过

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies
- **Phase 2 (Foundational)**: Depends on Phase 1 — blocks all user stories
- **Phase 3–5 (US1–US3)**: All depend on Phase 2; US2 and US3 do not block each other after foundation
- **Phase 6 (Polish)**: After the user stories you intend to ship (often US1 first for MVP)

### User Story Dependencies

- **US1**: After Phase 2. Depends on `ygm-user` + `ygm-mjs` + `ygm-order`
- **US2**: After Phase 2. Uses auth + `user_id`; no hard dependency on US1 code paths
- **US3**: After Phase 2. Uses `ygm_cat_profile` optionally; independent of US2

### Within Each User Story

- Entities/mappers before services before controllers
- Order state machine before `ygm_order_record` / `ygm_order_video` add-ons

### Parallel Opportunities

- T002 and T003; T005 parallel; T011–T014 parallel after T009–T010
- US1: T021–T023 parallel; T032–T033 parallel
- US2: T037–T039 parallel
- US3: T047 with T046 after DDL confirmed
- Phase 6: T052–T054 parallel

---

## Parallel Example: User Story 1

```bash
# After T028 exists, parallel tracks:
Task T021 "YgmCatProfileController → ygm_cat_profile in ygm-modules/ygm-user/.../YgmCatProfileController.java"
Task T025 "YgmCleanerProfileController → ygm_cleaner_profile in ygm-modules/ygm-mjs/.../YgmCleanerProfileController.java"

# Records vs video:
Task T032 "YgmOrderRecordController → ygm_order_record under ygm-modules/ygm-order/..."
Task T033 "YgmOrderVideoController → ygm_order_video under ygm-modules/ygm-order/..."
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 + Phase 2
2. Phase 3 (US1) through T034 minimum
3. Validate with `quickstart.md` and API manual tests
4. Demo/deploy

### Incremental Delivery

1. Foundation → US1 (交易闭环) → release
2. Add US2 (社交) → release
3. Add US3 (AI 评分) → release
4. Polish phase last

### Parallel Team Strategy

- Dev A: US1 order flow
- Dev B: US2 social (after T036–T039)
- Dev C: US3 AI service (after T045–T047)

---

## Notes

- [P] = parallelizable when files do not overlap and prerequisites are met
- [USn] maps to `specs/001-cat-care-platform/spec.md` user stories
- **Table names** must match `ygm_*` in `contracts/sql-schema.sql`; **Java types** follow `plan.md` (`YgmOrder`, `YgmCleanerProfile`, …)
- Split tasks that touch the same `YgmOrderServiceImpl.java` if merge conflicts hurt velocity
