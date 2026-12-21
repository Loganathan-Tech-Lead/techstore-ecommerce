#!/usr/bin/env bash
# Smoke test against the public ingress: products, success order, failure order.
set -euo pipefail
BASE="${TECHSTORE_BASE_URL:-}"
if [ -z "$BASE" ]; then
  IP=$(kubectl -n techstore get ingress techstore -o jsonpath='{.status.loadBalancer.ingress[0].ip}' 2>/dev/null || true)
  [ -n "$IP" ] || { echo "No ingress IP yet. kubectl -n techstore get ingress"; exit 1; }
  BASE="http://$IP"
fi
echo "Base: $BASE"
curl -fsS "$BASE/actuator/health"; echo
curl -fsS "$BASE/api/v1/products?size=2" | head -c 400; echo
python3 - "$BASE" <<'PYEOF'
import json,sys,time,urllib.request
base=sys.argv[1]
cust="30000000-0000-4000-8000-000000000001"
def call(method,path,body=None):
    req=urllib.request.Request(base+path,method=method,
        data=json.dumps(body).encode() if body else None,
        headers={"Content-Type":"application/json","Accept":"application/json"})
    with urllib.request.urlopen(req,timeout=30) as r: return json.load(r)
def order(sim):
    o=call("POST","/api/v1/orders",{"customerId":cust,"items":[{"sku":"ACC-MOUSE-PRO","name":"Precision Wireless Mouse","unitPrice":3499,"quantity":1}],"paymentMethod":"UPI_TEST","simulatePaymentFailure":sim,"currency":"INR"})
    oid=o["id"]; print("order",oid,"initial",o.get("status"))
    for _ in range(30):
        time.sleep(2); o=call("GET",f"/api/v1/orders/{oid}")
        print(" status",o.get("status"))
        if o.get("status") in ("CONFIRMED","CANCELLED"): return o
    raise SystemExit("order did not finish: "+str(o))
ok=order(False); assert ok["status"]=="CONFIRMED", ok
bad=order(True); assert bad["status"]=="CANCELLED", bad
print("AZURE SMOKE OK")
PYEOF
