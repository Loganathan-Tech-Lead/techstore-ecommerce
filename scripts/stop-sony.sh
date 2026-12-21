#!/usr/bin/env bash
set -euo pipefail
# Stop Sony-side containers (run on Sony). Volumes/data are kept.
cd "$(dirname "$0")/.."
docker compose -f docker-compose.sony.yml down
