#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

mvn --batch-mode --no-transfer-progress clean verify
./scripts/smoke-shaded-jar.sh
git diff --check
