#!/usr/bin/env bash
# The gate. One command, run before every merge and by CI.
#   1. Forbidden imports: a quick grep, so a layer break fails in a second.
#   2. Build, every test, and the jar (mvn verify). ArchitectureRulesTest repeats
#      rule 1 inside the test suite, so it cannot be skipped by running Maven alone.
# Stops at the first failure with a non-zero exit status.
#
# Needs JDK 17 and Maven on PATH. Override Maven's location with MVN=/path/to/mvn.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
SRC=src/main/java/theater

echo "== 1/2 Forbidden imports"
fail=0
check() {   # check <layer> <forbidden layer> [file to exempt]
  local hits
  hits=$(grep -rlE "^import (static )?theater\.$2\." "$SRC/$1" | grep -v "${3:-^$}" || true)
  if [ -n "$hits" ]; then
    echo "  $1 must not import $2:"; echo "$hits" | sed 's/^/    /'; fail=1
  fi
}
check domain application;  check domain infrastructure;  check domain ui
check application infrastructure;  check application ui
check infrastructure application;  check infrastructure ui
check ui infrastructure CompositionRoot.java      # the one documented exception
[ "$fail" -eq 0 ] || { echo "Gate failed: layer rule broken."; exit 1; }
echo "  none"

echo "== 2/2 Build and tests"
MVN="${MVN:-mvn}"
if ! command -v "$MVN" >/dev/null 2>&1; then
  echo "Maven not found. Install it, or run with MVN=/path/to/mvn bash scripts/check.sh" >&2
  exit 1
fi
"$MVN" --batch-mode verify

echo "Gate passed."
