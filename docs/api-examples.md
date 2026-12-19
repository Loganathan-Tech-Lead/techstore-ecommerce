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

## Swagger UI

- Catalog: http://localhost:8081/swagger-ui.html
- Customer: http://localhost:8082/swagger-ui.html
