"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import { ArrowLeft, CheckCircle2, Loader2, XCircle } from "lucide-react";
import { formatPrice } from "@/lib/api";
import { getOrder } from "@/lib/orders-api";
import type { Order } from "@/lib/types";
import { OrderStatusBadge } from "@/components/order-status-badge";

export default function OrderDetailPage() {
  const params = useParams<{ id: string }>();
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      setOrder(await getOrder(params.id));
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not load this order.");
    }
  }, [params.id]);

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => void load());
    return () => window.cancelAnimationFrame(frame);
  }, [load]);

  const pending = order?.status === "PENDING";
  useEffect(() => {
    if (!pending) return;
    const timer = window.setInterval(() => void load(), 2500);
    return () => window.clearInterval(timer);
  }, [pending, load]);

  return (
    <main className="mx-auto max-w-3xl px-4 py-10 sm:px-6">
      <Link href="/orders" className="inline-flex items-center gap-2 text-sm font-bold text-cyan-700 hover:underline">
        <ArrowLeft className="size-4" /> All my orders
      </Link>

      {error && (
        <div role="alert" className="mt-6 rounded-3xl border border-rose-200 bg-rose-50 p-5 text-rose-800">
          <p className="font-black">Order could not be loaded</p>
          <p className="mt-1 text-sm">{error}</p>
          <button type="button" onClick={() => void load()} className="mt-3 rounded-full bg-rose-600 px-5 py-2 text-sm font-bold text-white hover:bg-rose-700">
            Try again
          </button>
        </div>
      )}

      {order === null && !error && <p className="mt-8 text-slate-500">Loading order…</p>}

      {order && (
        <>
          <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
            <h1 className="text-3xl font-black tracking-tight text-slate-950">
              Order {order.id.slice(0, 8)}…
            </h1>
            <OrderStatusBadge status={order.status} />
          </div>
          <p className="mt-2 text-sm text-slate-500">
            Placed {new Date(order.createdAt).toLocaleString("en-IN")} · Payment {order.paymentMethod.replace("_", " ")} (test)
          </p>

          <section className="mt-8 rounded-3xl bg-white p-6 shadow-sm" aria-label="Order status timeline">
            <h2 className="text-lg font-black text-slate-950">Status</h2>
            <ol className="mt-5 space-y-5">
              <li className="flex gap-3">
                <CheckCircle2 className="mt-0.5 size-6 shrink-0 text-emerald-600" />
                <div>
                  <p className="font-bold text-slate-950">Order placed</p>
                  <p className="text-sm text-slate-500">Saved as PENDING; OrderCreated event published via the outbox.</p>
                </div>
              </li>
              <li className="flex gap-3">
                {order.status === "PENDING" ? (
                  <Loader2 className="mt-0.5 size-6 shrink-0 animate-spin text-amber-500" />
                ) : order.status === "CONFIRMED" ? (
                  <CheckCircle2 className="mt-0.5 size-6 shrink-0 text-emerald-600" />
                ) : (
                  <XCircle className="mt-0.5 size-6 shrink-0 text-rose-600" />
                )}
                <div>
                  <p className="font-bold text-slate-950">
                    {order.status === "PENDING" && "Reserving stock and taking test payment…"}
                    {order.status === "CONFIRMED" && "Stock reserved and test payment succeeded"}
                    {order.status === "CANCELLED" && "Order cancelled"}
                  </p>
                  <p className="text-sm text-slate-500">
                    {order.status === "PENDING" && "Inventory, payment and order services are exchanging Kafka events. This page refreshes automatically."}
                    {order.status === "CONFIRMED" && "The saga completed. A demo notification was recorded by the notification service."}
                    {order.status === "CANCELLED" && (order.failureReason ?? "The saga compensated and released any reserved stock.")}
                  </p>
                </div>
              </li>
            </ol>
          </section>

          <section className="mt-6 rounded-3xl bg-white p-6 shadow-sm">
            <h2 className="text-lg font-black text-slate-950">Items</h2>
            <ul className="mt-4 space-y-3">
              {order.items.map((item) => (
                <li key={item.sku} className="flex justify-between gap-4 text-sm">
                  <span className="text-slate-700">
                    {item.name} <span className="text-slate-400">({item.sku}) × {item.quantity}</span>
                  </span>
                  <span className="font-bold text-slate-950">{formatPrice(item.lineTotal, order.currency)}</span>
                </li>
              ))}
            </ul>
            <div className="mt-5 flex justify-between border-t border-slate-100 pt-4 text-lg font-black text-slate-950">
              <span>Total</span>
              <span>{formatPrice(order.totalAmount, order.currency)}</span>
            </div>
          </section>
        </>
      )}
    </main>
  );
}
