#!/usr/bin/env bash
# Scale an existing FULL TechStore AKS deploy down to the minimal profile:
# deletes cart/order/inventory/payment/notification deployments, the Kafka
# StatefulSet + its 8 GiB PVC, and their Services. Keeps frontend,
# api-gateway, catalog-service, customer-service, ingress and secrets.
# Code/images are untouched (portfolio/local full stack still works).
# Run in Azure Portal Cloud Shell (Bash), NOT Aspire terminal.
# Safe to re-run: everything uses --ignore-not-found.
set -euo pipefail
RG="${AZURE_RG:-techstore-rg}"
AKS="${AKS_NAME:-techstore-aks}"
az aks get-credentials -g "$RG" -n "$AKS" --overwrite-existing
kubectl -n techstore delete deployment cart-service order-service \
  inventory-service payment-service notification-service --ignore-not-found
kubectl -n techstore delete statefulset kafka --ignore-not-found
kubectl -n techstore delete service cart-service order-service \
  inventory-service payment-service notification-service kafka --ignore-not-found
# Kafka demo-data disk; deleting it stops that managed-disk cost.
kubectl -n techstore delete pvc data-kafka-0 --ignore-not-found
echo "Remaining:"
kubectl -n techstore get pods,svc,ingress
echo "Next: ./infra/azure/03-deploy-aks-minimal.sh (low requests + Recreate)"
