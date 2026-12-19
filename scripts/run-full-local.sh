#!/usr/bin/env bash
set -euo pipefail

# Starts the complete Phase 1 stack, including the Next.js frontend container.
docker compose --profile full up --build
