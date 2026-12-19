# ADR 0001: Use Next.js for the storefront

## Status
Accepted

## Context
TechStore is a public ecommerce storefront. Product pages need search-engine visibility, fast first paint, image optimization and CDN caching. The backend is Java/Spring Boot, so the frontend should integrate through stable APIs rather than share runtime code.

## Decision
Use Next.js + React + TypeScript for the storefront and initial admin UI. Use Tailwind CSS for styling. Generate or maintain typed API models that match the Spring Boot OpenAPI contracts.

## Consequences
- Netlify can host the frontend independently from Azure backend services.
- Server-rendered catalog pages improve SEO and perceived performance.
- Angular remains a valid alternative for enterprise admin-heavy systems, but Next.js gives a stronger ecommerce storefront and portfolio signal for this project.
