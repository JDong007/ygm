# Quickstart: 005 剩余功能联调

## 前置

- 与 [004 quickstart](../004-ygm-frontend-completion/quickstart.md) 相同：Node、依赖、`VITE_APP_BASE_URL`、可选 `VITE_API_ENCRYPT`、`VITE_AUTH_CLIENT_ID`。
- **差距与契约**：见本目录 [gap-matrix.md](./gap-matrix.md)、[contract-api-notes.md](./contract-api-notes.md)。

## 支付（小程序）

- 订单预下单：`POST /order/{id}/pay/prepay`（`payWay: 1` 微信需 `wxOpenid`）。
- 微信登录成功时若登录响应含 `openid`，会写入本地 `ygm_wx_openid`，退出登录会清除。

## 本特性验收顺序

1. **P1**：登录 → 预约/下单 → 订单列表/详情 → 支付或状态刷新（与 spec 场景一致）。
2. **P2**：猫咪档案、地址、预约页校验与空状态。
3. **P3**：喵友圈 feed / 发布 / 详情 / 评论失败态。
4. **P4**：对照 **版本冻结清单** 逐条点验扩展入口与状态。

## 命令

```bash
cd ygm-frontend
npm install
npm run type-check
npm run dev:h5
```

## 差距记录

以 [gap-matrix.md](./gap-matrix.md) 为准；任务勾选见 [tasks.md](./tasks.md)。

## 弱网（SC-002）

- 在开发者工具或系统网络设置中对网关域名节流（如 10s 级延迟），打开「我的订单」与喵友圈 feed，应出现加载中、内容或错误之一，而非长时间白屏（与 `http` 超时配置一致）。
