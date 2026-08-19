#!/usr/bin/env bash

set -euo pipefail

if ! command -v ab >/dev/null 2>&1; then
  echo "ApacheBench (ab) is required." >&2
  exit 1
fi

BASE_URL="${BASE_URL:-http://localhost:${WEB_PORT:-8088}}"
REQUESTS="${REQUESTS:-200}"
CONCURRENCY="${CONCURRENCY:-10}"

echo "Running a read-only health endpoint benchmark. requests=$REQUESTS concurrency=$CONCURRENCY"
ab -n "$REQUESTS" -c "$CONCURRENCY" -q "${BASE_URL%/}/api/health"
