# Gap matrix: 005 消费者端剩余功能

**范围**：`spec.md` US1–US4 与 `ygm-frontend/src/pages/**` 的映射；状态随迭代更新。

| Story | Spec 要点 | 主要页面 / 文件 | 状态 | 说明 |
|-------|-----------|-----------------|------|------|
| **US1** P1 | 预约→下单→列表/详情→支付与状态一致 | `pages/order/book.vue`, `create.vue`, `list.vue`, `detail.vue` | 进行中 | 详情：预下单 + 微信调起支付、支付中提示、返回刷新；列表：错误态用 `YgmEmptyState`；预约：地址/猫咪校验 |
| **US1** | 会话失效引导登录 | `utils/http.ts`, `utils/authSession.ts`, `utils/userProfileCache.ts` | 已对齐 | 401 清会话、重登；与 004 一致 |
| **US2** P2 | 档案、地址、预约必选校验 | `pages/user/cat-*.vue`, `address-*.vue`, `book.vue`, `cat-snapshots.vue` | 已补强 | 猫/址校验与展示；`bookingPickKeys` 与预约页 Storage key 统一 |
| **US3** P3 | Feed / 发布 / 详情反馈 | `pages/social/feed.vue`, `create.vue`, `detail.vue` | 已补强 | `MomentContentType` 统一；发布/上传/失败 toast；详情错误态 `YgmEmptyState`；评论加载失败提示 |
| **US4** P4 | 扩展能力可达、无误导入口 | `pages/mine/index.vue`, `pages/mjs/*.vue`, `pages/ai/score.vue` | **占位** | **冻结清单（T021）未下达前**：保留入口但须在清单签字后做 T022–T023 |

## P4 冻结清单（产品）

| 条目 | 页面 | 状态 |
|------|------|------|
| _待产品填写_ | `mjs/become-cleaner`, `mjs/safety-level`, `mjs/level-thresholds`, `ai/score` | T021 占位 |

## 契约与网关路径

- 网关对外前缀为 **`/order/**`**（StripPrefix 后对接 `OrderController`）。OpenAPI 文档中部分路径写作 `/orders/...`，**调用时以 `apiPaths.ts` 与网关为准**；详见 `contract-api-notes.md`。
