# Client HTTP Contract（006 沿用）

本特性 **不改变** 传输层协议；实现以 **`ygm-frontend`** 现有代码为基准，并与 **网关加密、R 包络、401** 行为保持一致。

| 主题 | 参考路径 |
|------|----------|
| 基址与超时 | `ygm-frontend/src/constants/config.ts` |
| R 包络 | `ygm-frontend/src/utils/rResponse.ts`、`ygm-frontend/src/api/client.ts` |
| 401 / 会话 | `ygm-frontend/src/utils/http.ts`、`ygm-frontend/src/utils/authSession.ts` |
| 登录加密 | `ygm-frontend/src/utils/apiEncryptRequest.ts` |

分节详解可与 `specs/005-complete-remaining-frontend/contracts/client-http-contract.md` 或 `specs/004-ygm-frontend-completion/contracts/client-http-contract.md` **保持一致**；006 强调 **v2.0 对齐** 时新增接口 **MUST** 仍走同一客户端与错误处理，不得在页面层绕过 `client`。

**OpenAPI**: 业务路径以 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` 为主；商城等增量以对应服务契约为准。
