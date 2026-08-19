#!/usr/bin/env bash

set -euo pipefail

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.phase11b.yml}"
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
GATEWAY_BASE_URL="${GATEWAY_BASE_URL:-http://localhost:${GATEWAY_PORT:-8089}}"

compose=(docker compose)
if [[ -f "$COMPOSE_ENV_FILE" ]]; then
  compose+=(--env-file "$COMPOSE_ENV_FILE")
fi
compose+=(-f "$COMPOSE_FILE")

lab_stopped=0

cleanup() {
  if [[ "$lab_stopped" -eq 1 ]]; then
    "${compose[@]}" start nacos-lab >/dev/null 2>&1 || true
  fi
}

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1" >&2
    exit 1
  fi
}

wait_for_url() {
  local url="$1"
  for _ in $(seq 1 60); do
    if curl --fail --silent --show-error "$url" >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  return 1
}

wait_for_proxy_failure() {
  local url="$1"
  for _ in $(seq 1 20); do
    if ! curl --fail --silent --show-error --max-time 3 "$url" >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  return 1
}

trap cleanup EXIT

require_command curl
require_command python3

echo "[phase11b] checking gateway readiness"
wait_for_url "${GATEWAY_BASE_URL}/actuator/health/readiness"

echo "[phase11b] checking nacos registrations"
curl --fail --silent --show-error \
  "${NACOS_BASE_URL}/nacos/v1/ns/instance/list?serviceName=shopping-gateway&groupName=DEFAULT_GROUP" \
  | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["hosts"], payload'

curl --fail --silent --show-error \
  "${NACOS_BASE_URL}/nacos/v1/ns/instance/list?serviceName=shopping-nacos-lab&groupName=DEFAULT_GROUP" \
  | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["hosts"], payload'

echo "[phase11b] checking gateway proxy"
curl --fail --silent --show-error "${GATEWAY_BASE_URL}/learn/nacos/ping" \
  | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["applicationName"]=="shopping-nacos-lab"; assert payload["registeredServiceName"]=="shopping-nacos-lab"'

echo "[phase11b] checking negative case"
"${compose[@]}" stop nacos-lab >/dev/null
lab_stopped=1

curl --fail --silent --show-error "${GATEWAY_BASE_URL}/actuator/health/readiness" >/dev/null
wait_for_proxy_failure "${GATEWAY_BASE_URL}/learn/nacos/ping"

"${compose[@]}" start nacos-lab >/dev/null
lab_stopped=0
wait_for_url "${GATEWAY_BASE_URL}/learn/nacos/ping"

echo "[phase11b] smoke passed"
