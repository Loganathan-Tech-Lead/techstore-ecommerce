#!/usr/bin/env bash
set -euo pipefail

GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"

echo "Gateway health"
curl -fsS "$GATEWAY_URL/actuator/health"
echo
echo "Categories"
curl -fsS "$GATEWAY_URL/api/v1/categories"
echo
echo "Products"
curl -fsS "$GATEWAY_URL/api/v1/products?size=3"
echo
echo "Demo customer"
curl -fsS "$GATEWAY_URL/api/v1/customers/30000000-0000-4000-8000-000000000001"
echo
echo "Phase 1 smoke OK. For the Phase 2 order saga run: ./scripts/smoke-phase2.sh"
