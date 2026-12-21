#!/usr/bin/env bash
# Run in Azure Portal Cloud Shell (post2logn) - Aspire local az login is blocked by security defaults.
# Read-only: who am I, which subscription, providers, quota hints. Creates nothing.
set -euo pipefail
command -v az >/dev/null || { echo "Azure CLI not installed: https://learn.microsoft.com/cli/azure/install-azure-cli"; exit 1; }
az version --query '"azure-cli"' -o tsv
echo "== Account (run 'az login' first if this fails) =="
az account show --query '{name:name,id:id,tenantId:tenantId,user:user.name,state:state}' -o table
echo "== Subscriptions =="
az account list --query '[].{name:name,id:id,isDefault:isDefault,state:state}' -o table
LOCATION="${AZURE_LOCATION:-indiasouthcentral}"
echo "== Providers needed in $LOCATION =="
for ns in Microsoft.ContainerService Microsoft.ContainerRegistry Microsoft.DBforPostgreSQL Microsoft.Network Microsoft.Compute; do
  echo -n "$ns: "; az provider show -n "$ns" --query registrationState -o tsv 2>/dev/null || echo "unknown"
done
echo "== B-series VM availability in $LOCATION (sample) =="
az vm list-skus -l "$LOCATION" --resource-type virtualMachines --query "[?name=='Standard_B2ms'].{name:name,restrictions:restrictions}" -o json 2>/dev/null | head -40 || true
echo
echo "NEXT: confirm subscription type/credits and set a budget alert in Azure Portal"
echo "(Cost Management > Budgets) BEFORE running 01-create-infra.sh."
