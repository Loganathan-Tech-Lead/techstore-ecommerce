#!/usr/bin/env bash
# Creates resource group + ACR + AKS (1x Standard_B2ms) + PostgreSQL B1ms via Bicep.
# Costs start when this runs. Confirm credits/budget first.
set -euo pipefail
cd "$(dirname "$0")/../.."
RG="${AZURE_RG:-techstore-rg}"
LOCATION="${AZURE_LOCATION:-indiasouthcentral}"
SUFFIX="${AZURE_SUFFIX:-$(az account show --query id -o tsv | tr -d '-' | cut -c1-6)}"
: "${POSTGRES_ADMIN_PASSWORD:?Set POSTGRES_ADMIN_PASSWORD env var (strong password, not committed)}"
echo "Resource group: $RG  Location: $LOCATION  Suffix: $SUFFIX"
az group create -n "$RG" -l "$LOCATION" --tags project=techstore purpose=learning-portfolio -o table
az deployment group create -g "$RG" -f infra/azure/main.bicep \
  -p suffix="$SUFFIX" location="$LOCATION" postgresAdminPassword="$POSTGRES_ADMIN_PASSWORD" \
  --query 'properties.outputs' -o json | tee /tmp/techstore-azure-outputs.json
ACR=$(python3 -c "import json;print(json.load(open('/tmp/techstore-azure-outputs.json'))['acrName']['value'])")
AKS=$(python3 -c "import json;print(json.load(open('/tmp/techstore-azure-outputs.json'))['aksName']['value'])")
echo "Attaching ACR $ACR to AKS $AKS (AcrPull)..."
az aks update -g "$RG" -n "$AKS" --attach-acr "$ACR" -o none
cat <<EOF

Save these for next scripts:
  export AZURE_RG=$RG AZURE_LOCATION=$LOCATION AZURE_SUFFIX=$SUFFIX
  export ACR_NAME=$ACR AKS_NAME=$AKS
Outputs also in /tmp/techstore-azure-outputs.json
EOF
