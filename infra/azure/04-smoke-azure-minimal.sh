#!/usr/bin/env bash
# Minimal-profile smoke: gateway health + catalog products + demo customer.
# (04-smoke-azure.sh tests orders/Kafka and will FAIL on minimal by design.)
set -euo pipefail
BASE="${TECHSTORE_BASE_URL:-}"
if [ -z "$BASE" ]; then
  IP=$(kubectl -n techstore get ingress techstore -o jsonpath='{.status.loadBalancer.ingress[0].ip}' 2>/dev/null || true)
  [ -n "$IP" ] || { echo "No ingress IP yet. kubectl -n techstore get ingress"; exit 1; }
  BASE="http://$IP"
fi
echo "Base: $BASE"
curl -fsS "$BASE/actuator/health"; echo
curl -fsS "$BASE/api/v1/products?size=2" | head -c 400; echo
curl -fsS "$BASE/api/v1/customers/30000000-0000-4000-8000-000000000001" | head -c 300; echo
echo "AZURE MINIMAL SMOKE OK"
