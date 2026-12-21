#!/usr/bin/env bash
set -euo pipefail

# One-time, idempotent: creates the Phase 2 databases in the EXISTING
# PostgreSQL volume (the docker-entrypoint-initdb.d scripts only run on a
# fresh volume, so an upgraded Phase 1 install needs this once).
# Safe to run again: existing databases are skipped.
#
# Single-host (Aspire only):   ./scripts/init-phase2-dbs.sh
# Split-host (run on Sony):    COMPOSE_FILE=docker-compose.sony.yml ./scripts/init-phase2-dbs.sh

cd "$(dirname "$0")/.."

COMPOSE_FILE="${COMPOSE_FILE:-docker-compose.yml}"
if [ "$COMPOSE_FILE" = "docker-compose.yml" ]; then
  COMPOSE=(docker compose --profile infra)
else
  COMPOSE=(docker compose -f "$COMPOSE_FILE")
fi

echo "Starting PostgreSQL using ${COMPOSE_FILE}..."
"${COMPOSE[@]}" up -d postgres

echo "Waiting for PostgreSQL..."
for i in $(seq 1 30); do
  if "${COMPOSE[@]}" exec -T postgres pg_isready -U "${POSTGRES_USER:-techstore}" -d postgres >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

for db in catalog_db customer_db cart_db inventory_db order_db payment_db; do
  exists="$("${COMPOSE[@]}" exec -T postgres psql -U "${POSTGRES_USER:-techstore}" -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='${db}'")"
  if [ "$exists" = "1" ]; then
    echo "OK  ${db} already exists"
  else
    "${COMPOSE[@]}" exec -T postgres psql -U "${POSTGRES_USER:-techstore}" -d postgres -c "CREATE DATABASE ${db}"
    echo "OK  ${db} created"
  fi
done

echo "Phase 2 databases ready."
