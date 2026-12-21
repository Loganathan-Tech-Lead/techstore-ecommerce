"use client";

import Link from "next/link";
import { useCallback, useEffect, useState } from "react";
import { formatPrice } from "@/lib/api";
import { listMyOrders } from "@/lib/orders-api";
import type { Order } from "@/lib/types";
import { OrderStatusBadge } from "@/components/order-status-badge";

export default function OrdersPage() {
  const [orders, setOrders] = useState<Order[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      setOrders(await listMyOrders());
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not load orders.");
    }
  }, []);

  useEffect(() => {
    const frame = window.requestAnimationFrame(() => void load());
    return () => window.cancelAnimationFrame(frame);
  }, [load]);

  const hasPending = orders?.some((order) => order.status === "PENDING") ?? false;
  useEffect(() => {
    if (!hasPending) return;
    const timer = window.setInterval(() => void load(), 3000);
    return () => window.clearInterval(timer);
  }, [hasPending, load]);

  return (
    <main className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8">
      <h1 className="text-4xl font-black tracking-tight text-slate-950">My orders</h1>
      <p className="mt-2 text-sm text-slate-500">
        Demo customer orders. Processing orders refresh automatically every few seconds.
      </p>

      {error && (
        <div role="alert" className="mt-6 rounded-3xl border border-rose-200 bg-rose-50 p-5 text-rose-800">
          <p className="font-black">Orders could not be loaded</p>
          <p className="mt-1 text-sm">{error}</p>
          <button type="button" onClick={() => void load()} className="mt-3 rounded-full bg-rose-600 px-5 py-2 text-sm font-bold text-white hover:bg-rose-700">
            Try again
          </button>
        </div>
      )}

      {orders === null && !error && <p className="mt-8 text-slate-500">Loading orders…</p>}

      {orders !== null && orders.length === 0 && (
        <div className="mt-8 rounded-3xl bg-white p-8 text-center shadow-sm">
          <p className="text-slate-600">No orders yet for the demo customer.</p>
          <Link href="/" className="mt-4 inline-block rounded-full bg-slate-950 px-6 py-3 font-bold text-white hover:bg-cyan-600">
            Browse products
          </Link>
        </div>
      )}

      <ul className="mt-8 space-y-4">
        {orders?.map((order) => (
          <li key={order.id}>
            <Link
              href={`/orders/${order.id}`}
              className="block rounded-3xl bg-white p-6 shadow-sm transition hover:shadow-md"
            >
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="font-black text-slate-950">Order {order.id.slice(0, 8)}…</p>
                  <p className="text-sm text-slate-500">
                    {new Date(order.createdAt).toLocaleString("en-IN")} · {order.paymentMethod.replace("_", " ")} ·{" "}
                    {order.items.reduce((sum, item) => sum + item.quantity, 0)} item(s)
                  </p>
                </div>
                <div className="flex items-center gap-4">
                  <span className="text-lg font-black text-slate-950">
                    {formatPrice(order.totalAmount, order.currency)}
                  </span>
                  <OrderStatusBadge status={order.status} />
                </div>
              </div>
              {order.status === "CANCELLED" && order.failureReason && (
                <p className="mt-3 text-sm text-rose-700">{order.failureReason}</p>
              )}
            </Link>
          </li>
        ))}
      </ul>
    </main>
  );
}
