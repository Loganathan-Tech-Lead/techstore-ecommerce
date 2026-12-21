#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
docker compose --profile infra --profile backend --profile phase2 --profile cache --profile full down
