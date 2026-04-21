# UI 模块与路由边界（006）

**目的**: 将 `spec.md` 用户故事与 FR 映射到 **当前/规划中的** 页面与 Tab，便于实现与验收时检查 **FR-014（无两套矛盾心智）**。

**最近更新（实现对齐）**: 已注册「订单评价」「领养/寻猫/救助地图占位」「猫咪助手」；首页「找喵洁士」修正为猫洁士列表；订单详情增加简报/应急联系人/支付状态细粒度与「去评价」入口。

## 当前 Tab（`src/pages.json`）

| Tab | 路径 | 主要覆盖 |
|-----|------|----------|
| 首页 | `pages/index/index` | 入口聚合；常用服务「找喵洁士」→ `pages/mjs/cleaner-list`。 |
| 预约 | `pages/order/book` | US1：下单起点；与 `create`/`list`/`detail`/`review` 同一闭环。 |
| 喵圈 | `pages/social/feed` | US3：动态流；`create`、`detail` 发布与互动。 |
| 我的 | `pages/mine/index` | 账户、扩展入口（领养/寻猫/地图/猫咪助手为占位或说明页）。 |

## 主要子页面（节选）

| 模块 | 路径前缀 | 规格映射 |
|------|----------|----------|
| 订单 | `pages/order/*` | FR-001/002/003、US1；`detail` 简报/应急联系人；`review` 评价占位 |
| 用户档案/地址 | `pages/user/*` | FR-003 |
| 喵洁士 | `pages/mjs/*` | FR-007、避雷针备注（`riskNotes` 等字段就绪时展示） |
| AI | `pages/ai/score`、`pages/ai/assistant` | US6（FR-011） |
| 领养/寻猫/地图 | `pages/adoption/index`、`pages/lost-cat/index`、`pages/rescue-map/index` | US5 占位，无假支付 |
| 认证 | `pages/auth/*` | FR-012 |

## 仍待后端/运营接入

- **商城**（US4 / FR-008）：分类、购物车、公益文案；未加 Tab 级假入口。  
- **领养/寻猫/地图**：当前为**说明型占位页**，替换为真实列表/地图需接 API。  
- **评价提交**：`pages/order/review` 为联调前占位；需接评价接口后对接 `ApiClient`。

## 多端

微信小程序与 H5 **同一套路由与文案**；平台差异（支付、地图等）用条件编译。
