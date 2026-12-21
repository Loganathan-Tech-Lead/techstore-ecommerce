#!/usr/bin/env bash
set -euo pipefail

# Phase 2 saga smoke test through the gateway:
#   1. success order  -> poll until CONFIRMED, stock decreases by 1
#   2. simulated payment failure -> poll until CANCELLED, stock restored
# Uses ACC-MOUSE-PRO (seed stock 120) so repeated runs stay safe.

GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"
export GATEWAY_URL

python3 - <<'PYEOF'
import json, os, sys, time, urllib.request

BASE = os.environ["GATEWAY_URL"]
CUSTOMER = "30000000-0000-4000-8000-000000000001"
SKU = "ACC-MOUSE-PRO"

def call(method, path, body=None):
    req = urllib.request.Request(BASE + path, method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Content-Type": "application/json", "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=15) as resp:
        return json.loads(resp.read().decode())

def stock():
    return call("GET", f"/api/v1/inventory/{SKU}")["availableQuantity"]

def place_order(simulate_failure):
    return call("POST", "/api/v1/orders", {
        "customerId": CUSTOMER,
        "items": [{"sku": SKU, "name": "Precision Pro Wireless Mouse", "unitPrice": 3999, "quantity": 1}],
        "paymentMethod": "UPI_TEST",
        "simulatePaymentFailure": simulate_failure,
        "currency": "INR",
    })

def poll(order_id, wanted, timeout=90):
    deadline = time.time() + timeout
    last = None
    while time.time() < deadline:
        order = call("GET", f"/api/v1/orders/{order_id}")
        last = order["status"]
        print(f"  order {order_id} status={last}")
        if last == wanted:
            return order
        if last in ("CONFIRMED", "CANCELLED"):
            break
        time.sleep(3)
    print(f"FAIL: order {order_id} expected {wanted}, last status {last}")
    sys.exit(1)

print("Gateway health:", call("GET", "/actuator/health"))
before = stock()
print(f"Stock {SKU} before: {before}")

print("1) Success order...")
order = place_order(False)
poll(order["id"], "CONFIRMED")
payment = call("GET", f"/api/v1/payments/order/{order['id']}")
print("  payment:", payment["status"], payment["mode"], payment["amount"])
assert payment["status"] == "SUCCEEDED", payment
after_success = stock()
print(f"Stock after success: {after_success}")
assert after_success == before - 1, (before, after_success)

print("2) Simulated payment failure order...")
order2 = place_order(True)
cancelled = poll(order2["id"], "CANCELLED")
print("  reason:", cancelled.get("failureReason"))
# Inventory release is async via Kafka; give it a few seconds.
for _ in range(20):
    if stock() == after_success:
        break
    time.sleep(3)
after_failure = stock()
print(f"Stock after failure+release: {after_failure}")
assert after_failure == after_success, (after_success, after_failure)

print("Recent notifications:")
for note in call("GET", "/api/v1/notifications/recent")[:4]:
    print(" -", note["type"], note["message"])

print("PHASE 2 SMOKE OK: CONFIRMED path, CANCELLED compensation path, stock reserve/release verified.")
PYEOF
