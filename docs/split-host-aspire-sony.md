# TechStore Phase 2 split-host deployment: Aspire + Sony

Phase 2 is 10 containers. The Aspire (3.5 GiB RAM) cannot comfortably run
all of them plus Next.js dev server plus Chrome. This split uses both
laptops on the same home Wi-Fi/LAN:

| Host | RAM | Runs |
|---|---|---|
| **Sony Vaio** (i3 M370) | ~1.93 GiB | PostgreSQL, Kafka, inventory-service, payment-service, notification-service |
| **Aspire 5733** (i3 M380) | 3.5 GiB | api-gateway, catalog, customer, cart, order, Next.js frontend (dev server), Chrome |

Sony hosts the stateful infra and the saga workers that take no browser
traffic. Aspire hosts everything the browser touches. Order-service on
Aspire publishes/consumes Kafka events on Sony; inventory/payment on Sony
complete the saga. Nothing about the application code changes — every
address is an environment variable.

## RAM math (honest version)

`mem_limit` values are ceilings, not usage. A Spring Boot service here
typically uses 180–260 MB RSS idle; PostgreSQL ~80–150 MB; Kafka with
`-Xmx320m` ~450–550 MB RSS.

Sony limits: PostgreSQL 320 + Kafka 576 + inventory 288 + payment 288 +
notification 224 = **1,696 MB of limits on a 1.93 GiB machine** that also
runs Ubuntu/Lubuntu (~350–500 MB). Limits deliberately sum close to
physical RAM; real usage should sit around 1.2–1.5 GB, with swap absorbing
build/startup spikes. If Sony swaps heavily during normal orders, close
the Sony desktop apps and browser — Sony is a server in this setup, not a
workstation. First image builds on Sony (Maven inside Docker) are the
heaviest moment; build once, then restarts are fast.

Aspire limits: gateway 384 + catalog 384 + customer 320 + cart 320 +
order 320 = **1,728 MB**, plus Next.js dev ~380 MB and Chrome. That fits
3.5 GiB with headroom that the single-host Phase 2 (10 containers,
~3.9 GB of limits before Chrome/Next) did not have. Zorba/model still
stays off during TechStore testing.

## How cross-host wiring works

- Aspire services reach PostgreSQL at `jdbc:postgresql://<SONY_IP>:5432/<db>`
  and Kafka at `<SONY_IP>:9094`.
- Gateway routes inventory/payment/notification to `http://<SONY_IP>:8084/8086/8087`;
  catalog/customer/cart/order stay on the Aspire Docker network.
- **Kafka dual listeners:** Sony-local containers use `kafka:9092`
  (INTERNAL listener, not published). Aspire uses `<SONY_IP>:9094`
  (EXTERNAL listener, advertised as `<SONY_IP>:9094`). Kafka returns the
  advertised address of whichever listener a client connected through, so
  both sides get an address they can actually reach. This is why
  `SONY_IP` must be Sony's real current LAN IP on both machines — if it is
  wrong, Aspire's order-service connects once and then fails to reach the
  broker address Kafka hands back.

## Step 0 — Wake Sony and get its IP

Sony was unreachable at 192.168.1.87 on 2026-12-19 (ping 100% loss,
`No route to host`) — off, in Windows/GRUB, suspended, or IP changed.

1. HDMI switch **Select → LED 3** to see Sony directly.
2. If black/no signal: short-press Sony power once (do not hold), boot
   **Ubuntu** (GRUB default), wait for the desktop.
3. If Ubuntu desktop shows but network is dead, press a key on Sony's
   built-in keyboard to wake it.
4. On Sony terminal:

```bash
hostname        # expect loganathan-vpceb34en
hostname -I     # first address is SONY_IP, e.g. 192.168.1.87
free -h
```

5. From Aspire terminal confirm:

```bash
ping -c 3 <SONY_IP>
ssh sony 'hostname; hostname -I; free -h; uptime'
```

If `ssh sony` still points at the old IP, update `~/.ssh/config` on Aspire
(`HostName` line under `Host sony`) to the new IP.

### Sony sleep prevention checks (run on Sony, do not assume)

A split-host infra machine must not suspend. Check, then fix only what is
actually wrong:

```bash
systemctl status sleep.target suspend.target hibernate.target hybrid-sleep.target --no-pager | grep -E 'Loaded|Active'
iw dev wlan0 get power_save 2>/dev/null || iwconfig 2>/dev/null | grep -i 'power management'
nmcli connection show --active
```

If sleep targets are not masked and Sony suspends when idle:

```bash
sudo systemctl mask sleep.target suspend.target hibernate.target hybrid-sleep.target
```

If Wi-Fi power save is on and Sony drops off the network when idle, turn
it off for the active connection (replace `<connection-name>` with the
name from `nmcli connection show --active`):

```bash
sudo nmcli connection modify "<connection-name>" 802-11-wireless.powersave 2
sudo nmcli connection up "<connection-name>"
```

Also set Sony Settings → Power → Screen blank = Never is **not** required
(display sleep does not stop SSH/Docker); automatic suspend must be Off.

## Step 1 — Docker on Sony (only if missing)

Check first, on Sony:

```bash
docker --version; docker compose version; groups | grep docker
```

If Docker is missing, install from Docker's official apt repository
(Ubuntu 22.04). Run on **Sony terminal**:

```bash
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo usermod -aG docker $USER
```

Then **log out and back in on Sony** (group change needs a new session),
and put Docker in manual-start mode like the Aspire so it does not slow
Sony boot or run when not needed:

```bash
sudo systemctl disable docker.service docker.socket containerd.service
sudo systemctl start docker
docker ps
docker compose version
```

Every later Sony session starts Docker manually with
`sudo systemctl start docker` before `./scripts/run-sony-infra.sh`.

## Step 2 — Get the code onto Sony

Option A (recommended, uses the public GitHub repo + this zip):

```bash
# Sony terminal
mkdir -p ~/work/projects/ecommerce-advanced
cd ~/work/projects/ecommerce-advanced
git clone https://github.com/Loganathan-Tech-Lead/techstore-ecommerce.git
cd techstore-ecommerce
```

Then copy `techstore-phase2-split.zip` from Aspire Downloads to Sony and
unzip over the clone (the zip contains the full Phase 2 + split files and
no `.env`, so nothing secret is overwritten):

```bash
# Aspire terminal (replace SONY_IP if changed)
scp ~/Downloads/techstore-phase2-split.zip sony:~/Downloads/
```

```bash
# Sony terminal
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
unzip -o ~/Downloads/techstore-phase2-split.zip
chmod 755 infra infra/postgres infra/postgres/init
chmod 644 infra/postgres/init/01-create-databases.sql
chmod +x scripts/*.sh
```

Option B (no clone): `scp` the zip, unzip it as the whole folder at
`~/work/projects/ecommerce-advanced/techstore-ecommerce` on Sony.

Do the same unzip-over on Aspire (preserves Aspire `.env`/`.env.local`):

```bash
# Aspire terminal
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
unzip -o ~/Downloads/techstore-phase2-split.zip
chmod 755 infra infra/postgres infra/postgres/init
chmod 644 infra/postgres/init/01-create-databases.sql
chmod +x scripts/*.sh
```

Note: Sony's PostgreSQL volume is **new and empty** — the init script
creates all six databases on first start and Flyway seeds catalog,
customer and inventory. Aspire's old Phase 1/2 database volume is not
used in split mode; demo data starts fresh on Sony. That is intended.

## Step 3 — Set .env on BOTH machines (only IPs to fill)

On **Sony** and on **Aspire**, in the repo folder:

```bash
cp -n .env.example .env
nano .env
```

Set exactly these lines (example values from 2026-12-19 — replace
`SONY_IP` with the address `hostname -I` printed on Sony in Step 0):

```ini
SONY_IP=192.168.1.87
ASPIRE_IP=192.168.1.25
POSTGRES_PASSWORD=<same value on both machines>
```

`SONY_IP` must be identical on both machines. `POSTGRES_PASSWORD` must
match too (Aspire services log in to Sony's PostgreSQL with it). Keep the
local-only default only on the home LAN; never commit `.env`.

## Step 4 — Sony firewall (LAN only)

Sony publishes PostgreSQL 5432, Kafka external 9094, inventory 8084,
payment 8086, notification 8087. Restrict them to the home LAN. Run on
**Sony terminal**:

```bash
sudo ufw allow from 192.168.1.0/24 to any port 5432 proto tcp comment 'TechStore postgres LAN'
sudo ufw allow from 192.168.1.0/24 to any port 9094 proto tcp comment 'TechStore kafka external LAN'
sudo ufw allow from 192.168.1.0/24 to any port 8084 proto tcp comment 'TechStore inventory LAN'
sudo ufw allow from 192.168.1.0/24 to any port 8086 proto tcp comment 'TechStore payment LAN'
sudo ufw allow from 192.168.1.0/24 to any port 8087 proto tcp comment 'TechStore notification LAN'
sudo ufw status numbered
```

Do not add router port-forwarding for any of these. Kafka's internal
9092 and controller 9093 are not published at all.

## Step 5 — Start Sony first, wait healthy

Sony terminal:

```bash
sudo systemctl start docker
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
COMPOSE_FILE=docker-compose.sony.yml ./scripts/init-phase2-dbs.sh
./scripts/run-sony-infra.sh
```

`init-phase2-dbs.sh` is idempotent; on a fresh Sony volume the databases
already exist from the init script and it just confirms them. First
`run-sony-infra.sh` builds three service images on Sony's HDD — expect
several minutes and swap use. Wait until logs settle and, in a second
Sony terminal (or via `ssh sony` from Aspire):

```bash
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
docker compose -f docker-compose.sony.yml ps
curl -s http://localhost:8084/actuator/health; echo
curl -s http://localhost:8086/actuator/health; echo
curl -s http://localhost:8087/actuator/health; echo
free -h
```

All three should print `{"status":"UP"}` (groups may also appear).

## Step 6 — Start Aspire side

Aspire terminal (stop any single-host Phase 1/2 containers first with
`./scripts/stop-local.sh`; Zorba off):

```bash
sudo systemctl start docker
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
./scripts/run-aspire-phase2.sh
```

The script pings Sony and probes ports 5432/9094/8084/8086/8087 before
starting, and refuses to run if `SONY_IP` is unset or Sony is
unreachable. Wait for gateway health in a second Aspire terminal:

```bash
curl -s http://localhost:8080/actuator/health; echo
curl -s "http://localhost:8080/api/v1/products?size=3"; echo
curl -s http://localhost:8080/api/v1/inventory/ACC-MOUSE-PRO; echo
```

Products come from catalog on Aspire reading PostgreSQL on Sony;
inventory is proxied by the gateway to Sony. Both answering proves the
split wiring.

## Step 7 — Smoke test + frontend

Aspire terminal:

```bash
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
./scripts/smoke-phase2.sh
./scripts/smoke-test.sh
cd frontend && npm run dev
```

Expect `PHASE 2 SMOKE OK` — success order CONFIRMED with stock −1, then
simulated payment failure CANCELLED with stock released, across both
hosts. Then browser test at http://localhost:3001: add product →
checkout → place order → Confirmed; repeat with simulate-failure ticked
→ Cancelled. `smoke-phase2.sh` is unchanged: it talks only to the Aspire
gateway (`GATEWAY_URL` can override, default `http://localhost:8080`).

## Step 8 — Commit and push (Aspire only)

Sony is a runtime host, not a second source of truth. Commit from Aspire:

```bash
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
git add .
git status --short
git commit -m "TechStore Phase 2 split-host: Aspire user-facing, Sony infra and saga workers"
git push
gh run list --limit 3
```

Confirm no `.env` is staged before committing. Watch CI go green.

## Stopping

```bash
# Aspire terminal
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
./scripts/stop-aspire.sh

# Sony terminal (or ssh sony)
cd ~/work/projects/ecommerce-advanced/techstore-ecommerce
./scripts/stop-sony.sh
```

Ctrl+C in each run terminal also stops that side; the stop scripts remove
the containers cleanly. Volumes (PostgreSQL/Kafka data on Sony) are kept.
Stop Aspire side before Sony side so order-service does not log Kafka/DB
connection errors during shutdown. Sony power-sync note: if Aspire
shutdown also shuts Sony down, stop containers first or accept Docker's
graceful SIGTERM handling — data volumes survive either way.

## If Sony's IP changes (DHCP)

Symptoms: Aspire preflight ping fails, or services log connection refused
to the old IP, or Kafka metadata errors after a Sony reboot.

1. On Sony: `hostname -I` — note the new IP.
2. Update `SONY_IP` in `.env` on **both** machines (Kafka's advertised
   external listener is baked from Sony's `.env`, so Sony side must
   restart too).
3. Restart Sony side (`./scripts/stop-sony.sh` then
   `./scripts/run-sony-infra.sh`), then Aspire side.
4. Update `~/.ssh/config` HostName for `sony` on Aspire.

Permanent fix: reserve Sony's IP in the router DHCP settings (bind Sony
Wi-Fi MAC to a fixed address, e.g. 192.168.1.87) so it never changes.
Get the MAC on Sony with `ip link show` (Wi-Fi interface `wlp2s0`).

## Troubleshooting

- **Aspire services restart-loop, DB connection refused:** Sony side not
  up yet, wrong `SONY_IP`, UFW rule missing, or `POSTGRES_PASSWORD`
  mismatch (check Sony logs: `docker compose -f docker-compose.sony.yml logs postgres`).
- **Order stuck PENDING:** check Kafka reachability from Aspire
  (`timeout 3 bash -c 'cat < /dev/null > /dev/tcp/<SONY_IP>/9094' && echo ok`),
  then inventory/payment logs on Sony, then order-service logs on Aspire.
  A wrong advertised listener shows as repeated metadata/connection
  errors mentioning an unreachable IP.
- **Gateway 502 on inventory/payment/notification only:** Sony service
  down or UFW blocking 8084/8086/8087; catalog/products still working
  confirms Aspire side is fine.
- **Sony very slow / swap thrashing during builds:** normal for first
  build on HDD + 1.93 GiB. Build once; do not rebuild both sides at the
  same time. Close Sony desktop apps.
- **Everything worked, then broke after Sony reboot:** Docker is manual
  mode on Sony — `sudo systemctl start docker` then
  `./scripts/run-sony-infra.sh`. Also re-check `hostname -I` for IP drift.
