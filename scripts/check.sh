#!/usr/bin/env bash
# The gate. One command that builds everything and runs every test.
# It stops at the first failure and returns a non-zero exit status.
#
# Needs JDK 17 and Maven on PATH. Override Maven's location with MVN=/path/to/mvn.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

MVN="${MVN:-mvn}"
if ! command -v "$MVN" >/dev/null 2>&1; then
  echo "Maven not found. Install it, or run with MVN=/path/to/mvn bash scripts/check.sh" >&2
  exit 1
fi

"$MVN" --batch-mode verify

echo "Gate passed."
