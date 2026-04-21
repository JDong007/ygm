# Phase 0 Research: 005-complete-remaining-frontend

## 1. 交付策略：按用户故事做差距闭环

**Decision**: 按 spec **P1→P4** 顺序排期；每个故事独立完成 **差距清单 → 改动 → 演示**。

**Rationale**: 「剩余功能」是集合型需求，按故事拆分可避免无限范围并便于验收。

**Alternatives considered**: 纯按页面目录平铺 — 拒绝 — 难以与业务优先级对齐。

---

## 2. 差距来源：规格与现状对照

**Decision**: 以 **`spec.md` 验收场景 + FR** 为「应然」；以当前 `ygm-frontend` 页面行为与联调记录为「实然」；差距表由团队在执行 `/speckit.tasks` 或迭代计划时落表。

**Rationale**: 不依赖一次性全量审计代码；优先保证 P1 主路径可演示。

**Alternatives considered**: 仅按接口列表驱动 — 拒绝 — 易与用户体验目标脱节。

---

## 3. 契约与类型

**Decision**: HTTP 形状仍以 **`specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml`** 为准；`apiPaths.ts` 与 `types/openapi.ts` / `domain.ts` 随差异更新。

**Rationale**: 与项目宪法 IV 及既有 004 约定一致。

---

## 4. P4 扩展能力范围

**Decision**: **发布前冻结清单**（产品/QA）；未冻结前 **不** 新增扩展入口；已存在但误导的入口按 spec FR-006 收敛（隐藏或补全）。

**Rationale**: 符合 spec Assumptions；避免范围蔓延。

---

## 5. NEEDS CLARIFICATION

Technical Context 中 **无** 未决 `NEEDS CLARIFICATION`；环境特定变量见 [quickstart.md](./quickstart.md)。
