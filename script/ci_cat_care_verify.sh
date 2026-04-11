#!/usr/bin/env bash
# 与 .github/workflows/cat-care-contracts.yml 使用同一套校验（本地 / CI 共用，避免命令分叉）
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

bash script/check_cat_care_contracts.sh

exec mvn -B -ntp test \
  -pl ygm-modules/ygm-cat-care-contract-tools,ygm-modules/ygm-mjs,ygm-modules/ygm-order,ygm-modules/ygm-social,ygm-modules/ygm-user,ygm-modules/ygm-ai \
  -am
