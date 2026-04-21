# Phase 0 Research: 004-ygm-frontend-completion

## 1. 跨端框架：uni-app + Vue 3

**Decision**: 继续使用现有 **uni-app 3.x + Vue 3 + Vite** 作为 C 端唯一工程载体。

**Rationale**: 仓库 `ygm-frontend` 已采用该栈，`package.json` 与 `pages.json` 路由已落地；一套代码覆盖 H5 / 小程序 / App，符合 spec 中「至少一种发布形态、按发布计划扩展」的假设。

**Alternatives considered**:

- **原生双端（Swift/Kotlin）**: 拒绝 — 与「完成现有前端工程」目标冲突，成本高。
- **仅 H5**: 拒绝 — 规格与脚本已包含小程序与 App 构建目标，需保留跨端能力。

---

## 2. 网络与后端集成：网关基址 + R 包络 + 可选请求体加密

**Decision**:

- 所有业务请求经 **`VITE_APP_BASE_URL`** 指向的网关根地址（无尾部斜杠，见 `AppConfig.baseUrl`）。
- 默认解析后端 **`R<T>` 包络**（`ApiClient` + `RResponse.parseQuiet`）；失败时统一 toast（可 `unwrapR: false` 绕过）。
- **登录/注册等** 使用 `postAuthJson`，按网关 **`api-decrypt`** 约定发送 **RSA 头 + AES 体**；本地未开加密时设 **`VITE_API_ENCRYPT=false`** 发明文 JSON。

**Rationale**: 与现有 `ygm-frontend/src/api/client.ts`、`utils/http.ts`、`apiEncryptRequest.ts` 一致，避免重复造协议。

**Alternatives considered**:

- **全量明文 JSON**: 仅开发环境；生产必须与网关加密策略一致。

---

## 3. 契约来源与演进

**Decision**: **权威 REST 形状**以仓库内 **`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`** 为准；前端 `src/types/openapi.ts` / `domain.ts` 与之对齐并逐步补全。

**Rationale**: 与后端、网关 StripPrefix 规则一致，便于联调与契约测试。

**Alternatives considered**:

- **仅依赖线上抓包**: 拒绝 — 不可复现、易漂移。

---

## 4. 鉴权与会话

**Decision**: 使用 **Bearer token**（Sa-Token）存储于本地封装存储；`HttpUtil` 在需登录请求上附加 `Authorization`；401 时清理会话并引导登录（具体页内逻辑以现有实现为准）。

**Rationale**: 对齐后端 Sa-Token 与 spec FR-001。

**Alternatives considered**: 无（与后端既定方案绑定）。

---

## 5. 测试与验收策略

**Decision**:

- **CI/本地**: `npm run type-check`（`vue-tsc --noEmit`）为基线。
- **发布前**: 按 **spec 用户故事 P1–P5** + **版本清单** 在目标渠道做端到端验证；003 切片仅验证「本期纳入」项。

**Rationale**: 与 spec SC-001～SC-005 及「可演示通过」一致；uni-app E2E 自动化未强制纳入本 plan。

**Alternatives considered**:

- **引入 Playwright 多端 E2E**: 可作为后续增强，非本 plan 阻塞项。

---

## 6. NEEDS CLARIFICATION 清理

本特性 Technical Context 中 **无** 未决 `NEEDS CLARIFICATION`；环境-specific 变量在 [quickstart.md](./quickstart.md) 与 [contracts/client-http-contract.md](./contracts/client-http-contract.md) 中说明。
