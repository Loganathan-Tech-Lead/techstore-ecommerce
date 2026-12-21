# API Examples

Base URL through the gateway: `http://localhost:8080`

## Catalog

```bash
curl "http://localhost:8080/api/v1/categories"
curl "http://localhost:8080/api/v1/products?category=audio&search=headphones&page=0&size=12&sort=price,asc"
curl "http://localhost:8080/api/v1/products/aero-14-creator-laptop"
```

Create a demo product:

```bash
curl -X POST "http://localhost:8080/api/v1/products"   -H "Content-Type: application/json"   -d '{
    "sku": "ACC-DEMO-1",
    "slug": "demo-usb-c-hub",
    "name": "Demo USB-C Hub",
    "brand": "TechStore",
    "description": "Seven-in-one USB-C hub for portfolio testing.",
    "price": 2999,
    "compareAtPrice": 3999,
    "currency": "INR",
    "stockQuantity": 25,
    "rating": 4.5,
    "imageUrl": null,
    "categorySlug": "accessories"
  }'
```

## Customer

```bash
curl "http://localhost:8080/api/v1/customers/30000000-0000-4000-8000-000000000001"
curl "http://localhost:8080/api/v1/customers?page=0&size=20"
```

Create a demo customer profile:

```bash
curl -X POST "http://localhost:8080/api/v1/customers"   -H "Content-Type: application/json"   -d '{
    "firstName": "Asha",
    "lastName": "Demo",
    "email": "asha.demo@example.com",
    "phone": "+91-9000000001",
    "address": {
      "label": "Home",
      "line1": "Demo Road",
      "city": "Chennai",
      "state": "Tamil Nadu",
      "postalCode": "600001",
      "countryCode": "IN",
      "defaultAddress": true
    }
  }'
```

## Cart (Phase 2)

```bash
# Get or create a cart (owner = customer UUID or guest id)
curl "http://localhost:8080/api/v1/carts/guest-1"

# Add an item (price snapshot; Phase 3 re-verifies against catalog)
curl -X POST "http://localhost:8080/api/v1/carts/guest-1/items" \
  -H "Content-Type: application/json" \
  -d '{"sku":"ACC-MOUSE-PRO","productName":"Precision Pro Wireless Mouse","unitPrice":3999,"currency":"INR","quantity":1}'

curl -X PUT "http://localhost:8080/api/v1/carts/guest-1/items/ACC-MOUSE-PRO" \
  -H "Content-Type: application/json" -d '{"quantity":2}'
curl -X DELETE "http://localhost:8080/api/v1/carts/guest-1/items/ACC-MOUSE-PRO"
curl -X DELETE "http://localhost:8080/api/v1/carts/guest-1"
```

## Orders (Phase 2 saga)

```bash
# Place an order (test payment). Status starts PENDING, then the Kafka
# saga moves it to CONFIRMED or CANCELLED. Poll the GET below.
curl -X POST "http://localhost:8080/api/v1/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "30000000-0000-4000-8000-000000000001",
    "items": [{"sku":"ACC-MOUSE-PRO","name":"Precision Pro Wireless Mouse","unitPrice":3999,"quantity":1}],
    "paymentMethod": "UPI_TEST",
    "simulatePaymentFailure": false,
    "currency": "INR"
  }'

# Demo compensation path: same call with "simulatePaymentFailure": true
# -> payment fails, order CANCELLED, reserved stock released.

curl "http://localhost:8080/api/v1/orders/<order-id>"
curl "http://localhost:8080/api/v1/orders?customerId=30000000-0000-4000-8000-000000000001"
```

## Inventory, payment, notifications (Phase 2)

```bash
curl "http://localhost:8080/api/v1/inventory"
curl "http://localhost:8080/api/v1/inventory/ACC-MOUSE-PRO"
curl "http://localhost:8080/api/v1/payments/order/<order-id>"
curl "http://localhost:8080/api/v1/notifications/recent"
```

## Swagger UI

- Catalog: http://localhost:8081/swagger-ui.html
- Customer: http://localhost:8082/swagger-ui.html
- Cart: http://localhost:8083/swagger-ui.html
- Inventory: http://localhost:8084/swagger-ui.html
- Order: http://localhost:8085/swagger-ui.html
- Payment: http://localhost:8086/swagger-ui.html
- Notification: http://localhost:8087/swagger-ui.html
