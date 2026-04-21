#!/usr/bin/env bash
# 与 .github/workflows/cat-care-contracts.yml 使用同一套校验（本地 / CI 共用，避免命令分叉）
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

bash script/check_cat_care_contracts.sh

# 根 pom 默认 skipTests=true；契约 CI 必须显式执行测试。约个喵契约类带 @Tag("dev") 以匹配 surefire <groups>${profiles.active}</groups>
exec mvn -B -ntp test -DskipTests=false \
  -pl ygm-modules/ygm-cat-care-contract-tools,ygm-modules/ygm-mjs,ygm-modules/ygm-order,ygm-modules/ygm-pay,ygm-modules/ygm-social,ygm-modules/ygm-user,ygm-modules/ygm-ai,ygm-modules/ygm-mall \
  -am
