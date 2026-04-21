# Client HTTP Contract（005 沿用）

本特性 **不改变** 传输层协议；实现以 **`ygm-frontend`** 现有代码为准：

| 主题 | 参考路径 |
|------|----------|
| 基址与超时 | `ygm-frontend/src/constants/config.ts` |
| R 包络 | `ygm-frontend/src/utils/rResponse.ts`、`ygm-frontend/src/api/client.ts` |
| 401 / 会话 | `ygm-frontend/src/utils/http.ts`、`ygm-frontend/src/utils/authSession.ts` |
| 登录加密 | `ygm-frontend/src/utils/apiEncryptRequest.ts` |

详细分节说明可与 `specs/004-ygm-frontend-completion/contracts/client-http-contract.md` 保持一致；005 仅强调 **补齐业务页面对契约的完整使用**，而非更换协议。
