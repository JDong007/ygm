# ygm-frontend

约个喵 C 端：**uni-app（Vue3 + Vite）** + **uni-ui**。

- **任务清单（按接口拆条）**：[tasks.md](./tasks.md) — 与 `docs/UX.md` 同步维护（F010）。
- **页面体验规范（风格 / 可读 / 模块 / 主题）**：[docs/UX.md](./docs/UX.md)

## 主题（奶白 / 奶黄 / 暗黑）

- 变量定义：`src/styles/themes.scss`（`.theme-cream-white`、`.theme-cream-yellow`、`.theme-dark`）。
- 切换与持久化：`ThemeUtil` / `useAppTheme()`（`src/utils/theme.ts`、`src/composables/useAppTheme.ts`），存储键 `ygm_app_theme`。
- 页面根节点使用 **铺满屏容器 + 主题 class**，例如：`<view :class="['page-root', themeClass]">`，样式里用 `var(--ygm-bg-page)` 等变量。
- H5 会同步设置 `html[data-theme]`，便于以后写全局选择器。

## 约定

- **静态资源（含 tabBar 图标）**：放在 **`src/static/`**（例如 `src/static/tab/*.png`）。根目录 `static/` 在 Vite 编译微信小程序时**可能不会被拷进代码包**，会导致 tabBar 图标丢失。
- **公共方法 / 通用逻辑**：放在 `src/utils/` 下，以 **工具类静态方法** 为主（如 `HttpUtil`、`StorageUtil`），页面与业务模块禁止复制粘贴同一套逻辑。
- **应用级常量**：`src/constants/`（如 `AppConfig`）。
- **接口根地址**：`.env.development` / `.env.production` 中的 `VITE_APP_BASE_URL`（勿提交密钥）；生产示例见 `.env.production.example`。

## 命令

**npm 或 pnpm 均可**（不要在同一目录混用两种 lock：二选一提交 `package-lock.json` 或 `pnpm-lock.yaml`）。

```bash
cd ygm-frontend
npm install
# 或：pnpm install
npm run dev:h5
# 或：pnpm dev:h5
```

微信小程序：

```bash
npm run dev:mp-weixin
# 或：pnpm dev:mp-weixin
```

### 打包成 App（Android / iOS）

uni-app 的 **安装包（apk/ipa）** 一般由 **DCloud 云打包** 或 **离线 SDK 原生工程** 生成；CLI 先打出 **App 端资源**，再交给 HBuilderX / 原生壳。

**1）命令行构建 App 资源**

```bash
pnpm run build:app
# 或：npm run build:app
```

产物通常在 `dist/build/app`（以终端输出为准）。  

**2）推荐：HBuilderX 云打包（省事）**

1. 安装 [HBuilderX](https://www.dcloud.io/hbuilderx.html)，**导入本目录** `ygm-frontend`（与 `package.json` 同级）。
2. 在 [DCloud 开发者中心](https://dev.dcloud.net.cn/) 创建应用，拿到 **AppID**，填到 `src/manifest.json` 的 `appid`（以及按需配置应用名称、图标、启动图等）。
3. 菜单 **发行 → 原生 App - 云打包**，选 Android / iOS，按向导登录账号、选证书，等待云端打出 **apk / ipa**。

**3）真机调试**

- HBuilderX：**运行 → 运行到手机或模拟器 → 选择设备**（需已 `pnpm install` / `npm install`）。
- 或 CLI：`pnpm run dev:app`（依赖本机 Android SDK / 模拟器环境，新手更建议用 HBuilderX 直连真机）。

**注意**

- 正式上架前在 `manifest.json` 里补齐 **应用标识、权限、隐私政策链接** 等；iOS 需 Apple 开发者账号与描述文件。
- 生产环境接口地址用 `.env.production` 的 `VITE_APP_BASE_URL`，与 H5/小程序一致。

类型检查：

```bash
npm run type-check
# 或：pnpm type-check
```

使用 **pnpm** 时，仓库已带 `ygm-frontend/.npmrc`（`shamefully-hoist`），减少 uni-app 依赖解析问题。若你从 npm 迁到 pnpm，可删掉 `package-lock.json` 后重新 `pnpm install`。

## uni-ui

已在 `src/pages.json` 配置 `easycom`，模板中可直接写 **uni-ui 已提供的** 组件名（如 `<uni-icons>`、`<uni-easyinput>` 等）。**`@dcloudio/uni-ui@1.5.x` 不包含 `uni-button`**，请使用 uni-app 原生 `<button type="primary">` 等；详见 [button](https://uniapp.dcloud.net.cn/component/button.html)。

## 与后端联调

网关 StripPrefix 后路径与 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` 对齐；具体路由以 `config/nacos/ygm-gateway.yml` 为准。
