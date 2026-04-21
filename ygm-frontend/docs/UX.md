# 约个喵 C 端 · 体验与视觉约定

接口契约：`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`（路径与网关 Strip 后一致）。

## 总体原则

1. **风格一致**：同一模块内卡片、列表项、按钮层级统一；跨模块复用 `uni-ui` + `src/styles/themes.scss` 变量，禁止页面内硬编码 `#333` 等散落色值。
2. **不刺眼**：背景用低饱和奶白/奶黄或暗黑深灰；避免大面积纯白 `#fff` 直铺整屏（卡片内白底可接受）；主色饱和度适中。
3. **字要看得清**：正文用 `var(--ygm-text-primary)`，说明用 `var(--ygm-text-secondary)`，次要信息用 `var(--ygm-text-muted)`；**禁止**把辅助文案降到比 `--ygm-text-muted` 更浅。字号用 `--ygm-font-body` / `--ygm-font-caption`，行高 `--ygm-line-body`。
4. **模块分明**：每个业务域独立分包/独立目录（如 `pages/order/`、`pages/user/`）；页面内用 `uni-section` / 卡片标题 / 留白（`--ygm-space-section`）区分区块，避免一屏堆满无标题列表。
5. **主题可切换**：三主题不变；新页面根节点必须带 `page-root` + `themeClass`（`useAppTheme()`），样式只引用 CSS 变量。

## 布局

- 页面根：`min-height: 100vh`，`padding` 含 `safe-area-inset-bottom`。
- 区块间距：`var(--ygm-space-section)`、`var(--ygm-space-block)`。
- 圆角：`var(--ygm-radius-card)`（容器）、`var(--ygm-radius-control)`（按钮/输入）。

## 与 OpenAPI 对齐

- 请求路径、方法、字段名与契约一致；`HttpUtil` 统一走网关 `VITE_APP_BASE_URL`。
- 后端 `R` 包络：`code` / `msg` / `data`，业务页只消费 `data`，错误提示用 `ToastUtil`。

## 待契约覆盖的接口

后端另有 CRUD 而契约未写的路径：**先补 OpenAPI 与契约测试，再写对应页面**（避免前后端各写一套）。
