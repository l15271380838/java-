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
DEMO_MESSAGE_EXPECTED="${DEMO_MESSAGE_EXPECTED:-${DEMO_MESSAGE:-phase11-demo-message-from-nacos}}"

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

require_command curl
require_command python3

echo "[phase11a] checking nacos-lab readiness"
wait_for_url "${LAB_BASE_URL}/actuator/health/readiness"

echo "[phase11a] checking nacos registration"
curl --fail --silent --show-error \
  "${NACOS_BASE_URL}/nacos/v1/ns/instance/list?serviceName=shopping-nacos-lab&groupName=DEFAULT_GROUP" \
  | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["hosts"], payload'

echo "[phase11a] checking ping endpoint"
curl --fail --silent --show-error "${LAB_BASE_URL}/learn/nacos/ping" \
  | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["applicationName"]=="shopping-nacos-lab"; assert payload["registeredServiceName"]=="shopping-nacos-lab"; assert payload["serverPort"]=="8080"; assert payload["activeProfiles"]'

echo "[phase11a] checking config endpoint"
curl --fail --silent --show-error "${LAB_BASE_URL}/learn/nacos/config" \
  | python3 -c 'import json,sys; expected=sys.argv[1]; payload=json.load(sys.stdin); assert payload["applicationName"]=="shopping-nacos-lab"; assert payload["dataId"]=="shopping-nacos-lab.yaml"; assert payload["demoMessage"]==expected' \
      "$DEMO_MESSAGE_EXPECTED"

echo "[phase11a] smoke passed"
