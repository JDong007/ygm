---
description: "约个喵 C 端（ygm-frontend）按 OpenAPI 拆分的实现任务"
---

# Tasks: ygm-frontend

**契约路径**：`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`  
**体验规范**：`ygm-frontend/docs/UX.md`（风格一致、不刺眼、可读、模块分明、三主题）  
**格式**：`[x]` 已完成 · `[ ]` 待做 · `[P]` 可并行（不同目录）

---

## Phase F0 — 基线（已完成）

- [x] F001 根目录建立 `ygm-frontend`：Vue3 + Vite + uni-app 依赖与 `package.json` / `vite.config.ts` / `tsconfig.json`
- [x] F002 配置 `src/pages.json` 首页、`manifest.json`、`index.html`、`src/main.ts`、`src/App.vue`
- [x] F003 接入 **uni-ui**：`easycom` + 首页示例组件
- [x] F004 工具类：`StorageUtil`、`ToastUtil`、`FormatUtil`、`ValidatorUtil`、`HttpUtil`、`AppConfig`（`src/utils/`、`src/constants/`）
- [x] F005 三主题：**奶白 / 奶黄 / 暗黑** + `ThemeUtil` + `useAppTheme()` + `src/styles/themes.scss` + 首页切换
- [x] F006 主题下字号/圆角/间距 CSS 变量写入 `themes.scss`（与 `docs/UX.md` 一致）

---

## Phase F1 — 设计系统与壳层（先于业务页铺满）

- [x] F010 通读 `docs/UX.md`，在 `README.md` 入口链到任务与 UX（若已链则改为维护同步说明）
- [x] F011 新建 `src/styles/layout.scss`：`.page-root`、`.ygm-section`、`.ygm-card` 等布局类，**仅使用主题变量**
- [x] F012 新建可复用容器 `src/components/YgmPageShell.vue`：统一 `page-root` + `themeClass` + 可选顶部槽位（减少每页复制）
- [x] F013 `pages.json` 配置 **tabBar**（或自定义底部导航组件）：至少四模块——**首页、订单、喵圈、我的**（文案与图标占位，风格与主题一致）
- [x] F014 将首页 `pages/index/index` 迁入壳层：主题切换可收进「我的」或保留在设置子页，避免与 tab 抢视觉
- [x] F015 封装 `src/utils/rResponse.ts`（或 `api/r.ts`）：解析 `code/msg/data`，`code===200` 返回 `data`，否则抛错供 `ToastUtil` 使用

---

## Phase F2 — API 路径与类型（对齐 OpenAPI）

- [x] F020 新建 `src/constants/apiPaths.ts`：`ORDERS`、`ORDER_BY_ID`、`CAT_PROFILES` 等**字符串常量**，与契约 `paths` 键一致
- [x] F021 新建 `src/types/openapi.ts`：`RLong`、`RVoid`、`RYgmOrder`、`YgmOrderCreateRequest`、`YgmOrderAcceptRequest`、`YgmScoreRequest` 等 **TypeScript 类型**（与契约 `components.schemas` 对齐，可手写）
- [x] F022 新建 `src/types/domain.ts`：列表项、分页等展示用 **VO**（从 `data` 映射，字段名与后端一致）
- [x] F023 `HttpUtil` 或包装 `src/api/client.ts`：统一 `Authorization`、错误 toast、可选 loading

---

## Phase F3 — 用户模块（契约：`/cat-profiles*`、`/user-addresses*`）

- [x] F030 [P] 页面 `pages/user/cat-list.vue`：**GET `/cat-profiles`** 列表展示（`uni-list` / 卡片列表，模块标题「我的猫咪」）
- [x] F031 [P] 页面 `pages/user/cat-detail.vue`：**GET `/cat-profiles/{id}`** 详情（只读字段分区：基础信息 / 备注）
- [x] F032 [P] 页面 `pages/user/cat-snapshots.vue`（或作为下单子步骤内嵌）：**GET `/cat-profiles/snapshots`** 快照列表（说明文案：用于订单 cat_info）
- [x] F033 [P] 页面 `pages/user/address-list.vue`：**GET `/user-addresses`** 服务地址列表（选点入口样式与订单创建联动预留）
- [x] F034 [P] 页面 `pages/user/address-detail.vue`：**GET `/user-addresses/{id}`** 地址详情（字段分区：联系人 / 门牌 / 备注）
- [x] F035 在 `pages.json` 注册上述路由；**我的** tab 跳转「地址列表」「猫档案列表」

> 注：后端另有猫档案/地址 **POST/PUT/DELETE**；**契约未列前先不纳入本表**，待 OpenAPI 补齐后加 F036+ 子任务。

---

## Phase F4 — 订单模块（契约：`/order*`）

- [x] F040 页面 `pages/order/create.vue`：**POST `/order`** 创建订单表单（字段对齐 `YgmOrderCreateRequest`：必选 + 可选展示；分区：服务时间 / 地址 / 金额）
- [x] F041 页面 `pages/order/detail.vue`：**GET `/order/{id}`** 详情（状态区、信息区、操作区模块分明）
- [x] F042 页面或 `detail` 内子区块：**GET `/order/{id}/available/cleaners`**（可选 `city` query）；列表 + 空态文案
- [x] F043 接单流程：**POST `/order/{id}/accept`**（请求体 `cleanerProfileId`；确认弹窗 + 成功回详情）
- [x] F044 完成流程：**POST `/order/{id}/complete`**（确认后刷新详情）
- [x] F045 订单 tab：列表占位页 `pages/order/list.vue`（若后端暂无列表契约，仅展示「从创建入口进入」+ 本地历史可选后续任务）

---

## Phase F5 — 喵洁士 / 配置（契约：`/cleaner/levels/thresholds`）

- [x] F050 页面 `pages/mjs/level-thresholds.vue`：**GET `/cleaner/levels/thresholds`** 展示 JSON（`uni-card` + 等宽字体 / 可折叠长文本；说明「等级规则」）

---

## Phase F6 — 社交（契约：`/moments/feed`）

- [x] F060 页面 `pages/social/feed.vue`：**GET `/moments/feed`**（`pageNum`/`pageSize`；下拉刷新 + 上拉占位；列表项模块：头像区 / 正文 / 元信息）

---

## Phase F7 — AI（契约：`/ai/cat/score`）

- [x] F070 页面 `pages/ai/score.vue`：**POST `/ai/cat/score`**（`YgmScoreRequest`：`photoUrl` 必填、`catId` 可选；分区：输入 / 结果展示 `RYgmAiScore`）

---

## Phase F8 — 联调与打磨

- [x] F080 环境文档：`.env.development` / `.env.production.example` 说明网关、鉴权获取方式（不写密钥）
- [x] F081 全页面走查：`docs/UX.md`（对比度、字号、模块间距、三主题切换无漏挂 `themeClass`）
- [x] F082 空态 / 失败态统一：`uni-icons` + 文案 + 重试按钮（工具方法放 `ToastUtil` / 小函数放 `utils`）
- [x] F083 小程序端主题与导航栏：`ThemeUtil.syncNavigationBar` 在二级页是否需 `onShow` 再调一次（按需修 `ThemeUtil`）

---

## Phase F9 — 契约外后端能力（依赖 OpenAPI 先扩容）

以下**不在当前 openapi-app-cat-care.yaml 中**，待 specs 与 `ygm-cat-care-contract-tools` 同步后再拆子任务：

- 用户：猫档案/地址 **写操作**；订单记录/视频；社交点赞评论关注；AI **compare** 等。

---

## 依赖提示

- **F1（壳层）** 建议在 **F3～F7** 大量写页面前完成，避免返工。
- **F2（类型与路径）** 与 **F3～F7** 可并行，但每个业务页至少依赖 **F021 + F020**。
