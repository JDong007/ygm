# Contracts: 005-complete-remaining-frontend

## 权威 REST OpenAPI

消费者 HTTP 路径与请求/响应形状以仓库内 **C 端 OpenAPI** 为联调权威：

- `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`

本特性 **不 fork** 完整 YAML；以前端与后端对齐为准，差异在 PR 中说明。

## 传输层与客户端约定

见 [client-http-contract.md](./client-http-contract.md)（与 004 工程实践一致：R 包络、加密、401 行为）。

## 与 004 的关系

- `004-ygm-frontend-completion`：首次全量交付与消费者基座。
- `005-complete-remaining-frontend`：**增量补齐** 差距；契约文件仍为上述 OpenAPI。
