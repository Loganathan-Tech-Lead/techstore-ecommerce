#!/usr/bin/env bash
set -euo pipefail

# Phase 2 stack: PostgreSQL + Kafka + gateway + catalog + customer +
# cart + inventory + order + payment + notification (no Redis, saves RAM).
# First time on an upgraded Phase 1 volume, run ./scripts/init-phase2-dbs.sh once.
# Frontend runs separately: cd frontend && npm run dev  (http://localhost:3001)
cd "$(dirname "$0")/.."
docker compose --profile phase2 up --build
