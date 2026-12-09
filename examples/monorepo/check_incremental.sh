#!/usr/bin/env bash
# Checks what a monorepo cares about: which actions a one-line change re-runs.
#   1. A change in one app re-augments that app only.
#   2. A body-only change in the shared library re-augments every app that uses it,
#      but recompiles none of them (their compile classpath is the library's header jar).
# Usage, from the repository root: examples/monorepo/check_incremental.sh [bazel flags...]
set -euo pipefail

BAZEL=${BAZEL:-bazel}
TARGETS=//examples/monorepo/...
APP=examples/monorepo/apps/hello/src/main/java/com/example/monorepo/hello/HelloResource.java
LIB=examples/monorepo/libs/greeting/src/main/java/com/example/monorepo/greeting/GreetingService.java

WORK=$(mktemp -d)
cp "$APP" "$WORK/app.java"
cp "$LIB" "$WORK/lib.java"
restore() { cp "$WORK/app.java" "$APP"; cp "$WORK/lib.java" "$LIB"; rm -rf "$WORK"; }
trap restore EXIT

# Builds the targets and prints the actions that ran, one per line.
build() {
  "$BAZEL" build "$@" "$TARGETS" --explain="$WORK/explain.txt" >/dev/null 2>&1
  sed -n "s/^Executing action '\([^']*\)'.*/\1/p" "$WORK/explain.txt"
}

expect() { # expect <description> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok: $1"
  else
    printf 'FAIL: %s\n  expected: %s\n  actual:   %s\n' "$1" "$2" "$3"
    exit 1
  fi
}

augmented() { grep -o 'augmentation for [a-z]*_augmented' | sed 's/augmentation for //' | sort | tr '\n' ' '; }
compiled_apps() { grep -c '^Building examples/monorepo/apps/' || true; }

build "$@" >/dev/null  # warm up

sed -i.bak 's/greet("hello", name)/greet("hello-changed", name)/' "$APP" && rm -f "$APP.bak"
actions=$(build "$@")
expect "a change in apps/hello re-augments hello only" "hello_augmented " "$(augmented <<<"$actions")"
cp "$WORK/app.java" "$APP"
build "$@" >/dev/null

sed -i.bak 's/"Hello "/"Hi "/' "$LIB" && rm -f "$LIB.bak"
actions=$(build "$@")
expect "a change in libs/greeting re-augments both apps" "admin_augmented hello_augmented " "$(augmented <<<"$actions")"
expect "a body-only change in libs/greeting recompiles no app" "0" "$(compiled_apps <<<"$actions")"
