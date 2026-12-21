#!/usr/bin/env bash
# Minimal-cost Azure demo: frontend + api-gateway + catalog + customer only.
# Drops cart/order/inventory/payment/notification/Kafka from the CLUSTER
# (code stays in repo for portfolio/local). This avoids needing a 2nd node:
# the full stack was Pending "Insufficient cpu" on 1x Standard_B2ms
# (node requests 1862m/98% including AKS system pods, 2026-12-20).
# Checkout/orders will NOT work in this profile; catalog browsing will.
# Run in Azure Portal Cloud Shell (Bash), NOT Aspire terminal.
set -euo pipefail
cd "$(dirname "$0")/../.."
RG="${AZURE_RG:-techstore-rg}"
AKS="${AKS_NAME:-techstore-aks}"
ACR="${ACR_NAME:?Set ACR_NAME (registry that holds the built images)}"
TAG="${IMAGE_TAG:-latest}"
: "${POSTGRES_FQDN:?Set POSTGRES_FQDN from 01 output}"
# Presence check only -- never print the password.
if [ -z "${POSTGRES_ADMIN_PASSWORD:-}" ]; then
  echo "POSTGRES_ADMIN_PASSWORD: MISSING - export it in this Cloud Shell session first (do not paste it in chat)."
  exit 1
fi
echo "POSTGRES_ADMIN_PASSWORD: SET (value not shown)"
PG_USER="${POSTGRES_ADMIN_USER:-techstoreadmin}"

az aks get-credentials -g "$RG" -n "$AKS" --overwrite-existing
kubectl apply -f k8s/namespace.yaml

# 1) Free CPU first: remove extra services from an existing full deploy.
#    --ignore-not-found makes this safe on a fresh cluster too.
echo "Removing extra deployments/statefulset/services (minimal profile)..."
kubectl -n techstore delete deployment cart-service order-service \
  inventory-service payment-service notification-service --ignore-not-found
kubectl -n techstore delete statefulset kafka --ignore-not-found
kubectl -n techstore delete service cart-service order-service \
  inventory-service payment-service notification-service kafka --ignore-not-found
# Kafka demo data PVC (8 GiB managed disk cost). Demo data only.
kubectl -n techstore delete pvc data-kafka-0 --ignore-not-found

# 2) Secrets from env vars (nothing printed, nothing committed).
kubectl -n techstore create secret generic techstore-secrets \
  --from-literal=SPRING_DATASOURCE_USERNAME="$PG_USER" \
  --from-literal=SPRING_DATASOURCE_PASSWORD="$POSTGRES_ADMIN_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply -f -

# 3) Image pull: Contributor role cannot assign AcrPull, so use an
#    imagePullSecret from the ACR admin credentials when available.
#    If the secret already exists it is refreshed the same way.
#    Credentials are passed via command substitution, never echoed.
if ACR_USER="$(az acr credential show -n "$ACR" --query username -o tsv 2>/dev/null)" \
   && [ -n "$ACR_USER" ]; then
  kubectl -n techstore create secret docker-registry acr-pull \
    --docker-server="$ACR.azurecr.io" \
    --docker-username="$ACR_USER" \
    --docker-password="$(az acr credential show -n "$ACR" --query 'passwords[0].value' -o tsv)" \
    --dry-run=client -o yaml | kubectl apply -f -
  kubectl -n techstore patch serviceaccount default \
    -p '{"imagePullSecrets":[{"name":"acr-pull"}]}'
  echo "imagePullSecret acr-pull: configured"
else
  echo "WARN: could not read ACR admin credentials for $ACR."
  echo "      Enable admin user on that ACR, or attach it (needs Owner):"
  echo "      az aks update -g $RG -n $AKS --attach-acr $ACR"
fi

# 4) Apply ONLY the minimal manifests (reuse existing k8s/ files).
for f in k8s/config.yaml k8s/catalog-service.yaml k8s/customer-service.yaml \
         k8s/api-gateway.yaml k8s/frontend.yaml k8s/ingress.yaml; do
  sed -e "s|__ACR_LOGIN_SERVER__|$ACR.azurecr.io|g" \
      -e "s|__IMAGE_TAG__|$TAG|g" \
      -e "s|__POSTGRES_FQDN__|$POSTGRES_FQDN|g" "$f" | kubectl apply -f -
done

# 5) Low requests + Recreate strategy so 4 pods fit beside AKS system
#    pods on one B2ms and old/new pods never double-book CPU.
for d in api-gateway catalog-service customer-service frontend; do
  kubectl -n techstore patch deployment/"$d" \
    -p '{"spec":{"strategy":{"type":"Recreate","rollingUpdate":null}}}'
  kubectl -n techstore set resources deployment/"$d" \
    --requests=cpu=50m,memory=128Mi
done

for d in catalog-service customer-service api-gateway frontend; do
  kubectl -n techstore rollout status "deployment/$d" --timeout=300s \
    || echo "WARN: $d not ready yet, check: kubectl -n techstore get pods"
done
kubectl -n techstore get pods,svc,ingress
echo "Minimal profile deployed. Smoke: ./infra/azure/04-smoke-azure-minimal.sh"
echo "Stop costs when idle: az aks stop -g $RG -n $AKS (plus stop PostgreSQL)"
