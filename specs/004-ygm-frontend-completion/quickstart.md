# Quickstart: ygm-frontend（004 消费者应用交付）

## 前置

- **Node.js**：与团队一致（建议 LTS）；包管理器可用 npm / pnpm / yarn（仓库以实际 lockfile 为准）。
- **后端 / 网关**：可访问的网关基址（开发或联调环境）。

## 安装

```bash
cd ygm-frontend
npm install
```

## 环境变量

在项目根或 `.env` / `.env.local` 中配置（Vite 前缀 **`VITE_`**）：

| 变量 | 说明 |
|------|------|
| `VITE_APP_BASE_URL` | 网关根地址，**不要**末尾斜杠，例如 `https://dev-gateway.example.com` |
| `VITE_API_ENCRYPT` | 设为 `false` 时登录等请求发明文 JSON（仅本地网关未开 `api-decrypt` 时使用） |
| `VITE_AUTH_CLIENT_ID` | OAuth 客户端 ID（默认见 `AppConfig.authClientId`） |

敏感信息勿提交仓库；各环境由 CI/CD 或本地 `.env.local` 注入。

## 常用命令

```bash
# H5 开发
npm run dev:h5

# 微信小程序（需本机微信开发者工具）
npm run dev:mp-weixin

# 类型检查（与 plan 中 Testing 一致）
npm run type-check
```

## 联调检查清单（最小）

1. `VITE_APP_BASE_URL` 可达，`/auth/**` 或既有登录接口能返回 token。
2. 登录后带 Bearer 的请求返回 200；401 时客户端能回到登录。
3. 任取一业务路径（如订单列表）验证 **R 包络** 解析与错误 toast。

## 权威契约

见 [contracts/README.md](./contracts/README.md) 与 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`。
