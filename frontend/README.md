# TechStore Frontend

Next.js + React + TypeScript storefront for the TechStore learning portfolio.

## Run locally

```bash
npm install
cp .env.example .env.local
npm run dev
```

Open http://localhost:3000.

The storefront first calls the Spring Boot API Gateway at `TECHSTORE_API_URL`. If the backend is not running, it uses built-in demo data so the UI can still be reviewed and deployed as a portfolio preview.

## Checks

```bash
npm run lint
npm run typecheck
npm run build
```
