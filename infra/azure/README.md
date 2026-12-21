# infra/azure

Bicep + az CLI scripts for TechStore Phase 4. Full guide: `docs/azure-deployment.md`.

Region default: `indiasouthcentral`, AKS 1.34, 1x Standard_B2ms. Run in Portal Cloud Shell (post2logn), not Aspire local az. Existing spring-ai AKS/DB/ACRs already in subscription - check credits/cost first.

Order: `00-check-subscription.sh` -> confirm credits/budget -> `01-create-infra.sh`
-> `02-build-push-acr.sh` -> deploy -> smoke.
Minimal-cost demo (recommended; full stack does not fit 1x B2ms):
`03-deploy-aks-minimal.sh` -> `04-smoke-azure-minimal.sh`
(frontend+gateway+catalog+customer only; checkout/orders off in Azure).
Full stack: `03-deploy-aks.sh` -> `04-smoke-azure.sh` (needs 2nd node).
Scale existing full deploy down: `05-remove-extra-services.sh`, then minimal.
Pause costs: `az aks stop` + stop PostgreSQL. Delete everything: `99-teardown.sh`.
