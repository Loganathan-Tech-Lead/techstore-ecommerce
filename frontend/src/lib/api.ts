import { demoCategories, demoProducts } from "./demo-data";
import type { Category, Product, ProductPage } from "./types";

const API_URL = process.env.TECHSTORE_API_URL ?? "http://localhost:8080";

async function fetchJson<T>(path: string): Promise<T | null> {
  try {
    const response = await fetch(`${API_URL}${path}`, {
      headers: { Accept: "application/json" },
      next: { revalidate: 60 },
      signal: AbortSignal.timeout(2500),
    });
    if (!response.ok) return null;
    return (await response.json()) as T;
  } catch {
    return null;
  }
}

export async function getCategories(): Promise<{ categories: Category[]; source: "api" | "demo" }> {
  const categories = await fetchJson<Category[]>("/api/v1/categories");
  return categories
    ? { categories, source: "api" }
    : { categories: demoCategories, source: "demo" };
}

export async function getProducts(search = "", category = ""): Promise<{ page: ProductPage; source: "api" | "demo" }> {
  const params = new URLSearchParams({ page: "0", size: "24", sort: "createdAt,desc" });
  if (search) params.set("search", search);
  if (category) params.set("category", category);
  const page = await fetchJson<ProductPage>(`/api/v1/products?${params.toString()}`);
  if (page) return { page, source: "api" };

  const normalizedSearch = search.trim().toLowerCase();
  const content = demoProducts.filter((product) => {
    const matchesCategory = !category || product.category.slug === category;
    const matchesSearch = !normalizedSearch ||
      `${product.name} ${product.brand} ${product.description}`.toLowerCase().includes(normalizedSearch);
    return matchesCategory && matchesSearch;
  });
  return {
    page: { content, page: 0, size: content.length, totalElements: content.length, totalPages: content.length ? 1 : 0 },
    source: "demo",
  };
}

export async function getProduct(slug: string): Promise<{ product: Product | null; source: "api" | "demo" }> {
  const product = await fetchJson<Product>(`/api/v1/products/${encodeURIComponent(slug)}`);
  if (product) return { product, source: "api" };
  return { product: demoProducts.find((item) => item.slug === slug) ?? null, source: "demo" };
}

export function formatPrice(value: number, currency = "INR") {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency,
    maximumFractionDigits: 0,
  }).format(value);
}
