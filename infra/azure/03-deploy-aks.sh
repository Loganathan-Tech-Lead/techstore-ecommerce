#!/usr/bin/env bash
# Deploys k8s/ manifests to AKS. Creates namespace + secret from env vars.
set -euo pipefail
cd "$(dirname "$0")/../.."
RG="${AZURE_RG:-techstore-rg}"
AKS="${AKS_NAME:-techstore-aks}"
ACR="${ACR_NAME:?Set ACR_NAME from 01 output}"
TAG="${IMAGE_TAG:-latest}"
: "${POSTGRES_FQDN:?Set POSTGRES_FQDN from 01 output}"
: "${POSTGRES_ADMIN_PASSWORD:?Set POSTGRES_ADMIN_PASSWORD}"
PG_USER="${POSTGRES_ADMIN_USER:-techstoreadmin}"
az aks get-credentials -g "$RG" -n "$AKS" --overwrite-existing
kubectl apply -f k8s/namespace.yaml
kubectl -n techstore create secret generic techstore-secrets \
  --from-literal=SPRING_DATASOURCE_USERNAME="$PG_USER" \
  --from-literal=SPRING_DATASOURCE_PASSWORD="$POSTGRES_ADMIN_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply -f -
# Render image registry + postgres host into manifests without editing git files.
# NOTE: sed placeholders __ACR_LOGIN_SERVER__, __IMAGE_TAG__, __POSTGRES_FQDN__.
for f in k8s/*.yaml; do
  [ "$f" = "k8s/namespace.yaml" ] && continue
  [ "$f" = "k8s/secrets.example.yaml" ] && continue
  sed -e "s|__ACR_LOGIN_SERVER__|$ACR.azurecr.io|g" \
      -e "s|__IMAGE_TAG__|$TAG|g" \
      -e "s|__POSTGRES_FQDN__|$POSTGRES_FQDN|g" "$f" | kubectl apply -f -
done
kubectl -n techstore rollout status statefulset/kafka --timeout=300s || true
for d in api-gateway catalog-service customer-service cart-service order-service inventory-service payment-service notification-service frontend; do
  kubectl -n techstore rollout status "deployment/$d" --timeout=300s || echo "WARN: $d not ready yet, check: kubectl -n techstore get pods"
done
kubectl -n techstore get pods,svc,ingress
echo "Ingress address may take a few minutes. Then run infra/azure/04-smoke-azure.sh"
