# Contracts: 004-ygm-frontend-completion

## 权威 REST OpenAPI

C 端 HTTP 路径与请求/响应形状以如下文件为 **联调权威**（与网关 StripPrefix 后各服务路径一致）：

- `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`

实现代码以 **`ygm-frontend`** 与后端仓库为准；YAML 用于对齐、评审与契约测试。

## 客户端集成约定

前端特有的传输层行为（R 包络、加密、环境变量）见：

- [client-http-contract.md](./client-http-contract.md)

## 变更流程

1. 后端或网关变更接口 → 更新 OpenAPI → 前端同步 `src/types` 与调用处。
2. 本目录 **不** 复制完整 OpenAPI 副本，避免双源；若需 feature 专用增量，可在此添加 **diff 说明** 或链接 PR。
