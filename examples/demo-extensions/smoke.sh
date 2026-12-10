#!/usr/bin/env bash
# Starts demo-extensions and calls one endpoint per extension (com.example.ext).
# Usage, from the repository root, after `bazel build //examples/demo-extensions`:
#   examples/demo-extensions/smoke.sh
set -euo pipefail

APP=bazel-bin/examples/demo-extensions/demo-extensions
BASE=http://localhost:8080
LOG=$(mktemp)

"$APP" >"$LOG" 2>&1 &
APP_PID=$!
trap 'kill $APP_PID 2>/dev/null || true; rm -f "$LOG"' EXIT

for i in $(seq 1 60); do
  curl -sf "$BASE/hello" >/dev/null && break
  if ! kill -0 $APP_PID 2>/dev/null; then echo "App exited early"; cat "$LOG"; exit 1; fi
  sleep 1
done

failed=0
check() { # check <extension> <expected substring> <curl args...>
  local name=$1 expected=$2; shift 2
  local body
  body=$(curl -s "$@" || true)
  if [[ "$body" == *"$expected"* ]]; then
    echo "ok: $name"
  else
    echo "FAIL: $name: expected '$expected' in: $body"
    echo "  response: $(curl -s -o /dev/null -w 'HTTP %{http_code}, %{content_type}' "$@" || true)"
    failed=1
  fi
}

json=(-H 'Content-Type: application/json')
check hibernate-validator '"hello":"ci"' "${json[@]}" -d '{"name":"ci"}' "$BASE/api/ext/validate"
check "hibernate-validator (blank name -> 400)" 400 -o /dev/null -w '%{http_code}' "${json[@]}" -d '{"name":""}' "$BASE/api/ext/validate"
check smallrye-fault-tolerance '"answer":"fallback"' "$BASE/api/ext/fallback"
check rest-client-jackson '"viaRestClient":"application.yaml"' "$BASE/api/ext/rest-client"
check config-yaml '"source":"application.yaml"' "$BASE/api/ext/config"
check opentelemetry '"valid":true' "$BASE/api/ext/trace"
check smallrye-openapi '/api/ext/validate' "$BASE/q/openapi"
curl -s "$BASE/api/ext/cache/7" >/dev/null
check "cache (second call not computed)" '"computed":1' "$BASE/api/ext/cache/7"
sleep 2
ticks=$(curl -s "$BASE/api/ext/scheduler" | sed -n 's/.*"ticks":\([0-9]*\).*/\1/p')
if [ "${ticks:-0}" -gt 0 ]; then echo "ok: scheduler ($ticks ticks)"; else echo "FAIL: scheduler: no ticks"; failed=1; fi

if [ $failed -ne 0 ]; then echo "--- app log"; cat "$LOG"; fi
exit $failed
