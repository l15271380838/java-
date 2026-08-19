#!/usr/bin/env bash

set -euo pipefail

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.phase9.yml}"
COMPOSE_ENV_FILE="${COMPOSE_ENV_FILE:-.env.phase9}"
BASE_URL="${BASE_URL:-http://localhost:${WEB_PORT:-8088}}"

if [[ ! -f "$COMPOSE_ENV_FILE" && -f .env.phase9.example ]]; then
  COMPOSE_ENV_FILE=.env.phase9.example
fi

compose=(docker compose)
if [[ -f "$COMPOSE_ENV_FILE" ]]; then
  compose+=(--env-file "$COMPOSE_ENV_FILE")
fi
compose+=(-f "$COMPOSE_FILE")

base_url="${BASE_URL%/}"

echo "Checking Nginx..."
curl --fail --silent --show-error "$base_url/nginx-health"

echo "Checking API through Nginx..."
api_health="$(curl --fail --silent --show-error "$base_url/api/health")"
grep -q '"status":"UP"' <<<"$api_health"

echo "Checking API readiness inside the Compose network..."
readiness="$("${compose[@]}" exec -T api curl --fail --silent --show-error http://127.0.0.1:8080/actuator/health/readiness)"
grep -q '"status":"UP"' <<<"$readiness"

echo "Phase 9 smoke checks passed."
