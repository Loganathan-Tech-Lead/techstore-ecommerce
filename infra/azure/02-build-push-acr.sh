#!/usr/bin/env bash
# Builds all images IN Azure (az acr build) - no local Docker load on Aspire/Sony.
set -euo pipefail
cd "$(dirname "$0")/../.."
RG="${AZURE_RG:-techstore-rg}"
ACR="${ACR_NAME:?Set ACR_NAME from 01 output}"
TAG="${IMAGE_TAG:-latest}"
for svc in api-gateway catalog-service customer-service cart-service order-service inventory-service payment-service notification-service; do
  echo "== Building $svc =="
  az acr build -r "$ACR" -t "techstore/$svc:$TAG" -f "backend/$svc/Dockerfile" .
done
echo "== Building frontend (same-origin browser API: NEXT_PUBLIC empty) =="
az acr build -r "$ACR" -t "techstore/frontend:$TAG" -f frontend/Dockerfile \
  --build-arg NEXT_PUBLIC_TECHSTORE_API_URL= frontend
az acr repository list -n "$ACR" -o table
