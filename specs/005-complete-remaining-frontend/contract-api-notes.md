# API 契约与前端路径说明（T005）

对照：`ygm-frontend/src/constants/apiPaths.ts`、`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`、网关 `Path=/order/**`。

## 订单

| OpenAPI path（文档） | 网关 / 前端实际路径 | 说明 |
|---------------------|---------------------|------|
| `GET /orders/{id}` | `GET /order/{id}` | 网关前缀 `/order`，与 `orderById` 一致 |
| `POST /orders/{id}/pay/prepay` | `POST /order/{id}/pay/prepay` | 预下单；body：`{ payWay, wxOpenid? }`（微信 JSAPI 需 openid） |
| `POST /orders/{id}/accept` | `POST /order/{id}/accept` | 接单（喵洁士） |
| `POST /orders/{id}/complete` | `POST /order/{id}/complete` | 用户确认完成 |

文档中 `orders` 复数与运行环境 **`/order` 单数**不一致时，**以网关与 `OrderController` 为准**。

## 其它

- 用户猫档案、地址等：前端路径已与各业务 Controller 约定一致；若 OpenAPI 与实现有字段差异，以联调响应为准并在 `types/domain.ts` / `openapi.ts` 增量补全。

## 调用侧注意

- **微信支付**：小程序需 `wxOpenid`；微信登录成功时若响应含 `openid`，写入 `ygm_wx_openid`（见 `authSession` 清理键）。
- **预下单返回**：`PayPrepayResult.wechatPayParams` 键名与 `uni.requestPayment`（`provider: wxpay`）一致：`timeStamp`、`nonceStr`、`package`、`signType`、`paySign`。
