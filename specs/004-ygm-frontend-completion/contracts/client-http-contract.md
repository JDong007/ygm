# Client HTTP Contract: ygm-frontend

本文档定义 **消费者应用** 与网关之间的传输层约定；业务 JSON 形状见 OpenAPI。

## 1. 基址

- 所有路径拼在 **`VITE_APP_BASE_URL`** 之后；基址 **无** 尾部斜杠。
- 超时默认 **30s**（`AppConfig.requestTimeoutMs`）。

## 2. 响应包络（R）

默认假设成功 HTTP 状态后，body 为后端统一 **`R<T>`** 结构；`ApiClient` 使用 `RResponse.parseQuiet` 解析 `data` / `msg` / `code`。

- 调用方可传 **`unwrapR: false`** 跳过解析（少见）。

## 3. 鉴权

- 需登录接口：`Authorization: Bearer <token>`（由 `HttpUtil` 与存储封装附加）。
- **登录/注册**：使用 `ApiClient.postAuthJson`，默认 **RSA 头 + AES 体**（与 `api-decrypt` 一致）；`VITE_API_ENCRYPT=false` 时发明文。

## 4. OAuth 客户端

- 请求头或 body 中携带 **`clientId`**（见 `VITE_AUTH_CLIENT_ID` / `AppConfig.authClientId`），与 `sys_client` 配置一致。

## 5. 错误与弱网

- 网络错误、非 2xx、R 业务码失败：统一 **toast**（除非关闭 `showErrorToast` / `unwrapR`）。
- 列表/详情须 **加载中** 与 **空状态**（`YgmEmptyState` 等），满足 spec FR-007 / SC-004。

## 6. 上传

- 多媒体走 **`ApiClient.uploadFile`**（multipart），长耗时接口可上调 `timeoutMs`。

## 7. 代码参考

| 能力 | 路径 |
|------|------|
| HTTP 底层 | `ygm-frontend/src/utils/http.ts` |
| R 解析 | `ygm-frontend/src/utils/rResponse.ts` |
| 统一出口 | `ygm-frontend/src/api/client.ts` |
| 加密载荷 | `ygm-frontend/src/utils/apiEncryptRequest.ts` |
| 环境常量 | `ygm-frontend/src/constants/config.ts` |
