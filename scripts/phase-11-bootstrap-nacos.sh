#!/usr/bin/env bash

set -euo pipefail

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.phase11a.yml}"
COMPOSE_ENV_FILE="${COMPOSE_ENV_FILE:-.env.phase11}"

if [[ ! -f "$COMPOSE_ENV_FILE" && -f .env.phase11.example ]]; then
  COMPOSE_ENV_FILE=.env.phase11.example
fi

if [[ -f "$COMPOSE_ENV_FILE" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$COMPOSE_ENV_FILE"
  set +a
fi

NACOS_BASE_URL="${NACOS_BASE_URL:-http://localhost:${NACOS_PORT:-8858}}"
LAB_BASE_URL="${LAB_BASE_URL:-http://localhost:${NACOS_LAB_PORT:-8081}}"
DATA_ID="${DATA_ID:-shopping-nacos-lab.yaml}"
GROUP="${GROUP:-DEFAULT_GROUP}"
DEMO_MESSAGE="${DEMO_MESSAGE:-phase11-demo-message-from-nacos}"

compose=(docker compose)
if [[ -f "$COMPOSE_ENV_FILE" ]]; then
  compose+=(--env-file "$COMPOSE_ENV_FILE")
fi
compose+=(-f "$COMPOSE_FILE")

escaped_message="${DEMO_MESSAGE//\\/\\\\}"
escaped_message="${escaped_message//\"/\\\"}"
content="$(printf 'learning:\n  nacos:\n    demo-message: "%s"\n' "$escaped_message")"

tmp_response="$(mktemp)"
trap 'rm -f "$tmp_response"' EXIT

echo "Publishing ${DATA_ID} to Nacos..."
published=0
for _ in $(seq 1 60); do
  http_code="$(
    curl --silent --show-error \
      --output "$tmp_response" \
      --write-out '%{http_code}' \
      --request POST \
      "${NACOS_BASE_URL}/nacos/v1/cs/configs" \
      --data-urlencode "dataId=${DATA_ID}" \
      --data-urlencode "group=${GROUP}" \
      --data-urlencode "content=${content}"
  )"

  if [[ "$http_code" == "200" ]] && grep -qx 'true' "$tmp_response"; then
    published=1
    break
  fi
  sleep 2
done

if [[ "$published" -ne 1 ]]; then
  echo "Failed to publish ${DATA_ID} to Nacos at ${NACOS_BASE_URL}." >&2
  cat "$tmp_response" >&2 || true
  exit 1
fi

echo "Published ${DATA_ID}."

if "${compose[@]}" ps --services --status running 2>/dev/null | grep -qx 'nacos-lab'; then
  echo "Restarting nacos-lab so it reloads config..."
  "${compose[@]}" restart nacos-lab >/dev/null

  for _ in $(seq 1 60); do
    if curl --fail --silent --show-error "${LAB_BASE_URL}/actuator/health/readiness" >/dev/null 2>&1; then
      echo "nacos-lab is ready again."
      exit 0
    fi
    sleep 2
  done

  echo "nacos-lab did not become ready after restart." >&2
  exit 1
fi

echo "nacos-lab is not running yet. Start it after bootstrap when needed."
