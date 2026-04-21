#!/usr/bin/env bash
# 校验约个喵契约文件副本是否与 specs 一致（提交前 / CI 可调用）。
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SPEC_OPENAPI="$ROOT/specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml"
RUNTIME_OPENAPI="$ROOT/ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/openapi-app-cat-care.yaml"
SPEC_SQL="$ROOT/specs/001-cat-care-platform/contracts/sql-schema.sql"
APPLIED_SQL="$ROOT/script/sql/update/update_cat_care_ygm_core.sql"
SPEC_OPENAPI_FOLLOW="$ROOT/specs/003-follow-on-capabilities/contracts/openapi-app-follow-on.yaml"
RUNTIME_OPENAPI_FOLLOW="$ROOT/ygm-modules/ygm-cat-care-contract-tools/src/main/resources/contracts/openapi-app-follow-on.yaml"

fail=0

if ! diff -q "$SPEC_OPENAPI" "$RUNTIME_OPENAPI" >/dev/null 2>&1; then
  echo "ERROR: OpenAPI 与 specs 不一致（应 cp specs -> ygm-cat-care-contract-tools）:" >&2
  diff -u "$SPEC_OPENAPI" "$RUNTIME_OPENAPI" | head -80 >&2 || true
  fail=1
else
  echo "OK: openapi-app-cat-care.yaml（specs 与 contract-tools）"
fi

if ! diff -q "$SPEC_SQL" "$APPLIED_SQL" >/dev/null 2>&1; then
  echo "ERROR: DDL 与 specs 不一致（应以 specs/sql-schema.sql 为准同步 script/sql/update/）:" >&2
  diff -u "$SPEC_SQL" "$APPLIED_SQL" | head -80 >&2 || true
  fail=1
else
  echo "OK: sql-schema.sql（specs 与 update_cat_care_ygm_core.sql）"
fi

if ! diff -q "$SPEC_OPENAPI_FOLLOW" "$RUNTIME_OPENAPI_FOLLOW" >/dev/null 2>&1; then
  echo "ERROR: 003 follow-on OpenAPI 与 contract-tools 不一致（应 cp specs -> ygm-cat-care-contract-tools）:" >&2
  diff -u "$SPEC_OPENAPI_FOLLOW" "$RUNTIME_OPENAPI_FOLLOW" | head -80 >&2 || true
  fail=1
else
  echo "OK: openapi-app-follow-on.yaml（specs 与 contract-tools）"
fi

exit "$fail"
