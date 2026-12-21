# TechStore Phase 4 — Azure deployment (AKS)

Learning + portfolio only. Demo data, test payments. **Cost control is part of
the design:** one resource group, smallest viable SKUs, stop when idle,
delete when done.

## Recommended path (one path, chosen)

| Piece | Choice | Why |
|---|---|---|
| Region | India South Central (`indiasouthcentral`) | Verified 2026-12-20: allowed by subscription policy (centralindia, indonesiacentral, indiasouthcentral, koreacentral, malaysiawest) and Standard_B2ms listed with 0 restrictions there; centralindia B2ms not listed / B2s_v2 restricted for this subscription |
| Resource group | `techstore-rg` | One delete = full teardown |
| Registry | ACR Basic | ~US$5/mo, `az acr build` builds in Azure (no Aspire/Sony load) |
| Kubernetes | AKS Free tier, version **1.34** (listed 1.31–1.37 in indiasouthcentral), **1 × Standard_B2ms** (2 vCPU / 8 GiB) | Smallest node that fits 8 JVMs + Kafka + frontend. B2s (4 GiB) is too small; B4ms (16 GiB) doubles node cost |
| Database | Azure PostgreSQL Flexible **Burstable B1ms**, 32 GiB, 6 databases (one per service) | Managed, stop/start supported |
| Kafka | Single-broker KRaft StatefulSet in AKS (`apache/kafka:3.9.0`, 8 GiB PVC) | Event Hubs Kafka endpoint adds cost + SASL complexity; in-cluster matches local compose and teaches StatefulSets. Demo only, no HA |
| Ingress | AKS application routing (managed NGINX) | One public IP/LB for frontend `/` + gateway `/api`, `/actuator` |
| Frontend | Next.js **in AKS**, same ingress | One URL, browser API same-origin (`NEXT_PUBLIC_TECHSTORE_API_URL` empty at build). Netlify remains an option later; it would need the public gateway URL + CORS |
| Secrets | k8s Secret from env vars at deploy time | Nothing secret in git. Key Vault is the production upgrade |

Alternative considered: **Azure Container Apps** — simpler and can scale to
zero, but hides Kubernetes, which is a stated learning goal. AKS it is.

## Cost estimate (pay-as-you-go, pre-tax, checked 2026-12-19 for Central India — re-verify for indiasouthcentral)

List-price based estimate, not a quote. Verify in Azure Pricing Calculator /
Cost Management for your subscription type before creating anything.

| Item | Basis | ~US$/month 24×7 |
|---|---|---:|
| AKS node Standard_B2ms | $0.0896/hr × 730 | 65 |
| Standard Load Balancer + rules | typical single ingress | 18 |
| Public IP (ingress) + AKS outbound IP | ~$3.65 each | 7 |
| Node OS disk 30 GiB + Kafka PVC 8 GiB | managed disks | 6 |
| ACR Basic | flat | 5 |
| PostgreSQL B1ms compute | list | 12 |
| PostgreSQL storage 32 GiB | $0.115/GiB | 4 |
| **Total 24×7** | | **~117/mo (~₹10,000, ~US$3.9/day)** |

**Paused** (`az aks stop` + stop PostgreSQL): node/LB compute stops; residual
ACR + disks + IPs + DB storage ≈ **US$15–20/mo**.
**Deleted** (resource group gone): **US$0**.
Free-trial credits: check expiry — a forgotten 24×7 cluster eats ~US$117/mo.
Set a **budget alert** first: Azure Portal → Cost Management → Budgets →
create (e.g. ₹2,000/mo, alert at 50/80/100% to your email). Budgets alert,
they do not hard-stop spend.

## Minimal-cost profile (recommended for the Azure demo)

Verified 2026-12-20: the full stack (frontend + gateway + 7 services +
Kafka) stayed `Pending / Insufficient cpu` on 1 × Standard_B2ms — node CPU
requests were 1862m (98%) including AKS system pods. Fixing that with a
2nd node roughly doubles node cost. Instead, deploy **minimal** to Azure
and keep the full stack in the repo/local for portfolio:

| | Minimal (Azure demo) | Full |
|---|---|---|
| Services | frontend, api-gateway, catalog, customer | + cart, order, inventory, payment, notification, Kafka |
| Works | Storefront, search/categories, product pages, customers API | + checkout, order saga, payments (test), notifications |
| Nodes | 1 × B2ms (requests 50m/128Mi each, Recreate) | Needs 2nd node or bigger node on this subscription |
| Extra cost avoided | 2nd node (~US$65/mo), Kafka 8 GiB PVC | — |
| Deploy | `03-deploy-aks-minimal.sh` | `03-deploy-aks.sh` |
| Smoke | `04-smoke-azure-minimal.sh` → `AZURE MINIMAL SMOKE OK` | `04-smoke-azure.sh` (orders; fails on minimal by design) |

Honest cost note: minimal does **not** remove the fixed costs (1 node,
load balancer/IPs, PostgreSQL B1ms, ACR Basic ≈ the ~US$117/mo 24×7 table
above). It avoids the *extra* node. The real savings are stopping when
idle and deleting `techstore-rg` when done (below). Also delete the unused
duplicate ACR if two exist (each Basic ≈ US$5/mo) once minimal pulls fine.

Already deployed full? Scale down in Cloud Shell, then deploy minimal:

```bash
cd ~/techstore
export ACR_NAME=techstoreacrci0ca7bf AKS_NAME=techstore-aks \
  POSTGRES_FQDN=techstore-pg-0ca7bf.postgres.database.azure.com
# POSTGRES_ADMIN_PASSWORD must be exported in THIS Cloud Shell session
# (ephemeral: closing it loses files + password; reset password if lost).
./infra/azure/05-remove-extra-services.sh
./infra/azure/03-deploy-aks-minimal.sh
./infra/azure/04-smoke-azure-minimal.sh
kubectl -n techstore get pods,ingress
```

Contributor role cannot assign AcrPull, so the minimal script configures an
`acr-pull` imagePullSecret from ACR admin credentials (never printed).
`az acr build` is unsupported in indiasouthcentral, hence the build ACR in
centralindia (`techstoreacrci0ca7bf`); AKS/PostgreSQL stay indiasouthcentral.

## Step 0 — check subscription (creates nothing)

Run in **Azure Portal Cloud Shell** (browser `>_` pane, Bash, signed in as
post2logn) — Aspire local `az login` is blocked by security defaults
(530035) and must not be retried in loops. Upload/clone the repo in Cloud
Shell, then:

```bash
./infra/azure/00-check-subscription.sh
```

**Existing resources caution (verified 2026-12-19/20):** this Azure for
Students subscription already has spring-ai AKS (Stopped, Standard_B2s_v2),
vm-kafka-es (deallocated), logan-spring-db PostgreSQL B1ms (Ready) and two
Basic ACRs (loganspringacr, springaiacr2026) in Central India. Check
credits/Cost Management and those resources' ongoing cost (DB, ACRs, disks,
public IPs) before creating TechStore infra; do not delete them without an
explicit decision.

Confirm: subscription name/type, credits + expiry, budget alert set.
**Do not run Step 1 until that is confirmed.**

## Step 1 — create infra (costs start)

```bash
export POSTGRES_ADMIN_PASSWORD='<strong password you save in your password manager>'
./infra/azure/01-create-infra.sh
```

Creates `techstore-rg`: ACR, AKS (1×B2ms, app routing), PostgreSQL B1ms +
6 databases, attaches ACR to AKS. Note outputs (ACR name, PostgreSQL FQDN).

## Step 2 — build images in Azure

```bash
export ACR_NAME=<from step 1 output>
./infra/azure/02-build-push-acr.sh
```

`az acr build` for 8 backend services + frontend. No local Docker needed.

## Step 3 — deploy to AKS

```bash
export POSTGRES_FQDN=<from step 1 output>
./infra/azure/03-deploy-aks.sh
kubectl -n techstore get pods,ingress -w
```

First start: Flyway seeds catalog/customer/inventory demo data automatically.

## Step 4 — smoke test

```bash
./infra/azure/04-smoke-azure.sh
```

Expect `AZURE SMOKE OK`: products list, success order → CONFIRMED,
simulate-failure order → CANCELLED. Then open `http://<ingress-ip>/` in
Chrome: add product → checkout → place order → Confirmed; repeat with
simulate-failure → Cancelled. That public URL is the portfolio demo link
(HTTP only; add a domain + cert-manager/app-routing TLS later if wanted).

## Pause / resume / delete

```bash
# Pause (nights/weekends): stops node + control plane compute.
# PostgreSQL name from 01 output (2026-12-20 deploy: techstore-pg-0ca7bf).
az aks stop -g techstore-rg -n techstore-aks
az postgres flexible-server stop -g techstore-rg -n techstore-pg-0ca7bf
# Resume (wait 15-30 min after a stop before starting, per Microsoft guidance)
az postgres flexible-server start -g techstore-rg -n techstore-pg-0ca7bf
az aks start -g techstore-rg -n techstore-aks
# Delete everything (demo data lost; type DELETE-TECHSTORE when asked)
./infra/azure/99-teardown.sh
az group exists --name techstore-rg   # expect: false when deletion finishes
```

## Azure Pipelines

`azure-pipelines.yml`: Test → BuildImages (ACR via Docker task) → DeployAKS
(Kubernetes task). Before enabling, create in Azure DevOps:
- Service connection (Azure Resource Manager) named e.g. `techstore-azure`
- Docker registry service connection to the ACR
- Variable group `techstore-azure-vars`: `containerRegistry`, `acrName`,
  `aksResourceGroup`, `aksClusterName`, `postgresFqdn`, secret
  `postgresAdminPassword` (mark secret; Key Vault link preferred)
No credentials are committed in the repo.

## Troubleshooting

- Pod `Pending`: node full — `kubectl -n techstore describe pod <pod>`;
  check requests vs B2ms allocatable. Do not add a second node without
  accepting ~US$65/mo more.
- Pod `CrashLoopBackOff`: `kubectl -n techstore logs <pod>` — usually DB
  password/FQDN secret or Kafka not ready yet (order/inventory/payment retry).
- DB connection timeout: PostgreSQL firewall allows Azure services only;
  AKS egress IP is covered by the `0.0.0.0` rule. Local `psql` from home
  needs your home IP added as a firewall rule (remove it after).
- Ingress no IP after 10 min: `kubectl -n app-routing-system get pods`;
  app routing add-on may still be provisioning.
- ImagePullBackOff: ACR attach missing — rerun
  `az aks update -g techstore-rg -n techstore-aks --attach-acr <acr>`.
- Costs higher than estimate: Cost Management → Cost analysis by resource;
  usual culprits are extra LoadBalancer services/IPs and Log Analytics
  ingestion (not enabled here by default).
