#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8088}"
USERNAME="${USERNAME:-admin}"
PASSWORD="${PASSWORD:-Admin@123}"

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1" >&2
    exit 1
  fi
}

require_command curl
require_command python3

echo "[phase10] checking nginx and legacy health"
curl -fsS "${BASE_URL}/nginx-health" >/dev/null
curl -fsS "${BASE_URL}/api/health" >/dev/null

echo "[phase10] fetching captcha"
captcha_response="$(curl -fsS "${BASE_URL}/api/auth/captcha")"
captcha_json="$(python3 -c 'import json,sys; payload=json.loads(sys.stdin.read()); print(json.dumps(payload["data"]))' <<<"${captcha_response}")"
captcha_id="$(python3 -c 'import json,sys; print(json.load(sys.stdin)["captchaId"])' <<<"${captcha_json}")"
captcha_code="$(python3 -c 'import json,sys; print(json.load(sys.stdin)["captchaCode"])' <<<"${captcha_json}")"

login_payload="$(python3 -c 'import json,sys; print(json.dumps({"username":sys.argv[1],"password":sys.argv[2],"captchaId":sys.argv[3],"captchaCode":sys.argv[4]}))' "${USERNAME}" "${PASSWORD}" "${captcha_id}" "${captcha_code}")"

echo "[phase10] logging in through gateway"
login_response="$(curl -fsS -X POST "${BASE_URL}/api/auth/login" -H 'Content-Type: application/json' -d "${login_payload}")"
token="$(python3 -c 'import json,sys; print(json.loads(sys.stdin.read())["data"]["token"])' <<<"${login_response}")"
auth_header="Authorization: Bearer ${token}"

echo "[phase10] checking legacy route passthrough"
curl -fsS "${BASE_URL}/api/auth/me" -H "${auth_header}" | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["code"]=="SUCCESS"'

echo "[phase10] checking product-service routes"
products_response="$(curl -fsS "${BASE_URL}/api/shop/products?pageNum=1&pageSize=5" -H "${auth_header}")"
python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["code"]=="SUCCESS"; assert "list" in payload["data"]' <<<"${products_response}"

categories_response="$(curl -fsS "${BASE_URL}/api/shop/products/categories" -H "${auth_header}")"
python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["code"]=="SUCCESS"; assert isinstance(payload["data"], list)' <<<"${categories_response}"

product_id="$(python3 -c 'import json,sys; payload=json.load(sys.stdin); data=payload["data"]["list"]; print(data[0]["id"] if data else "")' <<<"${products_response}")"
if [[ -n "${product_id}" ]]; then
  curl -fsS "${BASE_URL}/api/shop/products/${product_id}" -H "${auth_header}" | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["code"]=="SUCCESS"; assert payload["data"]["id"]'
fi

echo "[phase10] checking undisrupted admin route"
curl -fsS "${BASE_URL}/api/users?pageNum=1&pageSize=1" -H "${auth_header}" | python3 -c 'import json,sys; payload=json.load(sys.stdin); assert payload["code"]=="SUCCESS"'

echo "[phase10] smoke passed"
