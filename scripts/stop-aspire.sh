#!/usr/bin/env bash
set -euo pipefail
# Stop Aspire-side containers (run on Aspire). Sony side keeps running
# until stopped on Sony with ./scripts/stop-sony.sh
cd "$(dirname "$0")/.."
docker compose -f docker-compose.aspire.yml down
