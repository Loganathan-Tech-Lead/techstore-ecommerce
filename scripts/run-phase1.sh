#!/usr/bin/env bash
set -euo pipefail

# Starts PostgreSQL, catalog, customer and gateway.
# Frontend runs separately with: cd frontend && npm run dev
# This keeps memory lower on the Aspire laptop.
docker compose --profile backend up --build
