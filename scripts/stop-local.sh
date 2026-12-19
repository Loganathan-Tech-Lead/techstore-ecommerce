#!/usr/bin/env bash
set -euo pipefail

docker compose --profile infra --profile backend --profile phase2 --profile full down
