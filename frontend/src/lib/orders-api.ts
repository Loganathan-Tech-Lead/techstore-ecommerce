import type { Order, PaymentMethod } from "./types";

/**
 * Browser-side API base for checkout/orders. The catalog pages fetch
 * server-side via TECHSTORE_API_URL; checkout runs in the browser, so it
 * needs the NEXT_PUBLIC_ variant pointing at the gateway the browser can
 * reach (locally http://localhost:8080).
 */
export const BROWSER_API_URL =
  process.env.NEXT_PUBLIC_TECHSTORE_API_URL ?? "http://localhost:8080";

export const DEMO_CUSTOMER_ID = "30000000-0000-4000-8000-000000000001";

export type CreateOrderInput = {
  items: { sku: string; name: string; unitPrice: number; quantity: number }[];
  paymentMethod: PaymentMethod;
  simulatePaymentFailure: boolean;
};

async function browserFetch<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${BROWSER_API_URL}${path}`, {
      ...init,
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      signal: AbortSignal.timeout(15000),
    });
  } catch {
    throw new Error(
      `Could not reach the TechStore backend at ${BROWSER_API_URL}. ` +
        "Start the Phase 2 stack on the Aspire (./scripts/run-phase2.sh) and try again.",
    );
  }
  if (!response.ok) {
    let detail = `Request failed (${response.status})`;
    try {
      const body = (await response.json()) as { detail?: string; title?: string };
      detail = body.detail ?? body.title ?? detail;
    } catch {
      // keep the status-based message
    }
    throw new Error(detail);
  }
  return (await response.json()) as T;
}

export function createOrder(input: CreateOrderInput): Promise<Order> {
  return browserFetch<Order>("/api/v1/orders", {
    method: "POST",
    body: JSON.stringify({
      customerId: DEMO_CUSTOMER_ID,
      items: input.items,
      paymentMethod: input.paymentMethod,
      simulatePaymentFailure: input.simulatePaymentFailure,
      currency: "INR",
    }),
  });
}

export function getOrder(id: string): Promise<Order> {
  return browserFetch<Order>(`/api/v1/orders/${encodeURIComponent(id)}`);
}

export function listMyOrders(): Promise<Order[]> {
  return browserFetch<Order[]>(`/api/v1/orders?customerId=${DEMO_CUSTOMER_ID}`);
}
