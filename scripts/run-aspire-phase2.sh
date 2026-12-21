#!/usr/bin/env bash
set -euo pipefail

# ASPIRE side of the split-host Phase 2 deployment.
# Run ONLY on the Aspire, AFTER the Sony side is up and healthy.
# Starts gateway, catalog, customer, cart and order; database, Kafka,
# inventory, payment and notification are reached on Sony via SONY_IP.
# Frontend separately: cd frontend && npm run dev  (http://localhost:3001)
# Guide: docs/split-host-aspire-sony.md
cd "$(dirname "$0")/.."

if [ ! -f .env ]; then
  echo "ERROR: .env missing. Run: cp .env.example .env  then set SONY_IP to Sony's current LAN IP."
  exit 1
fi
# shellcheck disable=SC1091
set -a; . ./.env; set +a
if [ -z "${SONY_IP:-}" ] || [ "$SONY_IP" = "192.168.1.XXX" ]; then
  echo "ERROR: set SONY_IP in .env to Sony's current LAN IP (on Sony run: hostname -I)."
  exit 1
fi

echo "Checking Sony at ${SONY_IP} ..."
if ! ping -c 1 -W 2 "$SONY_IP" >/dev/null 2>&1; then
  echo "ERROR: Sony ${SONY_IP} does not answer ping."
  echo "Wake Sony (HDMI LED 3, Ubuntu desktop), check its IP with hostname -I on Sony,"
  echo "update SONY_IP in .env on BOTH machines, start Sony side first:"
  echo "  Sony terminal: ./scripts/run-sony-infra.sh"
  exit 1
fi
for port in 5432 9094 8084 8086 8087; do
  if timeout 3 bash -c "cat < /dev/null > /dev/tcp/${SONY_IP}/${port}" 2>/dev/null; then
    echo "OK  Sony port ${port} reachable"
  else
    echo "WARN Sony port ${port} not reachable yet (service still starting, or UFW rule missing - see guide)"
  fi
done

echo "Aspire side starting. Stop with Ctrl+C, then ./scripts/stop-aspire.sh"
docker compose -f docker-compose.aspire.yml up --build
