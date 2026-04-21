# Quickstart: 006-product-v2-app-alignment

## 环境

- **仓库路径**: `ygm-frontend/`（与根目录 `pom` 同级）。
- **Node**: 与 `ygm-frontend/package.json` 及团队约定一致（建议 LTS）。
- **环境变量**: 基址与网关地址见 `ygm-frontend/src/constants/config.ts`（或项目 `.env*`），与 **`VITE_APP_BASE_URL`** 及部署一致。

## 安装与类型检查

```bash
cd ygm-frontend
pnpm install   # 或 npm install / yarn，以锁文件为准
pnpm run type-check
```

合并前 **必须** 通过 `vue-tsc --noEmit`（`package.json` 中 `type-check`）。

## 本地运行（择一）

```bash
# H5
pnpm run dev:h5

# 微信小程序（需本机微信开发者工具）
pnpm run dev:mp-weixin
```

## 冒烟路径（与 `spec.md` 对齐）

1. **登录/注册** → 会话有效；401 行为符合 `client-http-contract.md`。  
2. **P1**: `预约/创建订单` → `订单列表/详情` → 支付与状态一致；若有服务完成流，确认进入评价或提示。  
3. **P1**: 订单详情中若后端启用：**简报/录像入口**、**应急联系人**（若必填）、喵洁士侧 **避雷针/等级**（使用喵洁士相关页面）。  
4. **P2**: 喵圈 feed → 发布 → 详情互动；审核态可见。  
5. **P2**: 商城（若已接路由）分类 → 详情 → 下单链路；公益文案可见性。  
6. **P3**: 领养/寻猫/地图/AI 按当期冻结清单抽样一条。

## 相关文档

- 规格: `specs/006-product-v2-app-alignment/spec.md`  
- HTTP 约定: `specs/006-product-v2-app-alignment/contracts/client-http-contract.md`  
- OpenAPI: `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`  
