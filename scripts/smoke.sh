#!/bin/bash
# Smoke test for contest-platform 12 services
set -e
BASE_URL=${1:-http://localhost:8080}
PASS=0
FAIL=0

check() {
  local name=$1 path=$2
  local code
  code=$(curl -s -o /dev/null -w '%{http_code}' "${BASE_URL}${path}")
  if [ "$code" = "200" ]; then
    echo "[OK]   $name -> $code"
    PASS=$((PASS+1))
  else
    echo "[FAIL] $name -> $code (expected 200)"
    FAIL=$((FAIL+1))
  fi
}

echo "=== Smoke Test ==="
for svc in gateway auth user contest team project submission judge leaderboard search notification ops; do
  check "$svc" "/api/v1/$svc/ping"
done

echo "=== Result: $PASS passed, $FAIL failed ==="
[ $FAIL -eq 0 ] && exit 0 || exit 1
