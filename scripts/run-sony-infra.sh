#!/usr/bin/env bash
set -euo pipefail

# SONY side of the split-host Phase 2 deployment.
# Run ONLY on the Sony Vaio. Starts PostgreSQL, Kafka, inventory,
# payment and notification. Guide: docs/split-host-aspire-sony.md
cd "$(dirname "$0")/.."

if [ ! -f .env ]; then
  echo "ERROR: .env missing. Run: cp .env.example .env  then set SONY_IP to this machine's LAN IP (hostname -I)."
  exit 1
fi
# shellcheck disable=SC1091
set -a; . ./.env; set +a
if [ -z "${SONY_IP:-}" ] || [ "$SONY_IP" = "192.168.1.XXX" ]; then
  echo "ERROR: set SONY_IP in .env to Sony's current LAN IP. This machine reports:"
  hostname -I || true
  exit 1
fi

echo "Sony side starting (SONY_IP=${SONY_IP})..."
echo "First build on Sony HDD takes a while. Stop with Ctrl+C, then ./scripts/stop-sony.sh"
docker compose -f docker-compose.sony.yml up --build
