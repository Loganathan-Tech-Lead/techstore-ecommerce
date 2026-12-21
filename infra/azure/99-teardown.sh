#!/usr/bin/env bash
# Deletes the WHOLE resource group. Demo data is lost. Confirmation required.
set -euo pipefail
RG="${AZURE_RG:-techstore-rg}"
az account show --query '{subscription:name,id:id}' -o table
echo "This deletes resource group: $RG (AKS, ACR, PostgreSQL, disks, IPs)"
read -r -p "Type DELETE-TECHSTORE to confirm: " ans
[ "$ans" = "DELETE-TECHSTORE" ] || { echo "Aborted."; exit 1; }
az group delete -n "$RG" --yes --no-wait
echo "Deletion started. Verify: az group show -n $RG (should fail when done)"
