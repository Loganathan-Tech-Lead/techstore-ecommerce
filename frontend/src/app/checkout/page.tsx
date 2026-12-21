"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { ArrowLeft, ShieldCheck } from "lucide-react";
import { formatPrice } from "@/lib/api";
import { createOrder } from "@/lib/orders-api";
import type { PaymentMethod } from "@/lib/types";
import { useCart } from "@/components/cart-provider";

const PAYMENT_OPTIONS: { value: PaymentMethod; label: string; hint: string }[] = [
  { value: "UPI_TEST", label: "UPI (test)", hint: "Demo UPI charge — no real money moves." },
  { value: "CARD_TEST", label: "Card (test)", hint: "Demo card charge — never enter a real card." },
  { value: "COD", label: "Cash on Delivery", hint: "Pay when the demo parcel arrives." },
];

export default function CheckoutPage() {
  const { items, subtotal, clear } = useCart();
  const router = useRouter();
  const [name, setName] = useState("Demo Customer");
  const [email, setEmail] = useState("demo@techstore.example");
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>("UPI_TEST");
  const [simulateFailure, setSimulateFailure] = useState(false);
  const [placing, setPlacing] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function placeOrder() {
    setError(null);
    setPlacing(true);
    try {
      const order = await createOrder({
        items: items.map(({ product, quantity }) => ({
          sku: product.sku,
          name: product.name,
          unitPrice: product.price,
          quantity,
        })),
        paymentMethod,
        simulatePaymentFailure: simulateFailure,
      });
      clear();
      router.push(`/orders/${order.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Something went wrong placing the order.");
      setPlacing(false);
    }
  }

  if (items.length === 0) {
    return (
      <main className="mx-auto max-w-3xl px-4 py-16 sm:px-6">
        <h1 className="text-3xl font-black text-slate-950">Checkout</h1>
        <div className="mt-6 rounded-3xl bg-white p-8 text-center shadow-sm">
          <p className="text-slate-600">Your cart is empty, so there is nothing to check out yet.</p>
          <Link href="/" className="mt-4 inline-block rounded-full bg-slate-950 px-6 py-3 font-bold text-white hover:bg-cyan-600">
            Browse products
          </Link>
          <p className="mt-4 text-sm text-slate-500">
            Already ordered? <Link href="/orders" className="font-bold text-cyan-700 hover:underline">View my orders</Link>
          </p>
        </div>
      </main>
    );
  }

  return (
    <main className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8">
      <Link href="/" className="inline-flex items-center gap-2 text-sm font-bold text-cyan-700 hover:underline">
        <ArrowLeft className="size-4" /> Continue shopping
      </Link>
      <h1 className="mt-4 text-4xl font-black tracking-tight text-slate-950">Checkout</h1>
      <p className="mt-2 flex items-center gap-2 text-sm text-slate-500">
        <ShieldCheck className="size-4 text-emerald-600" />
        Demo checkout — test payments only, no real money moves.
      </p>

      {error && (
        <div role="alert" className="mt-6 rounded-3xl border border-rose-200 bg-rose-50 p-5 text-rose-800">
          <p className="font-black">Order could not be placed</p>
          <p className="mt-1 text-sm">{error}</p>
        </div>
      )}

      <div className="mt-8 grid gap-8 lg:grid-cols-[1fr_380px]">
        <section className="space-y-6">
          <div className="rounded-3xl bg-white p-6 shadow-sm">
            <h2 className="text-lg font-black text-slate-950">Customer (demo)</h2>
            <label className="mt-4 block text-sm font-bold text-slate-700">
              Full name
              <input
                value={name}
                onChange={(event) => setName(event.target.value)}
                className="mt-1 w-full rounded-2xl border border-slate-200 px-4 py-3 font-normal outline-none focus:border-cyan-500"
              />
            </label>
            <label className="mt-4 block text-sm font-bold text-slate-700">
              Email
              <input
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                type="email"
                className="mt-1 w-full rounded-2xl border border-slate-200 px-4 py-3 font-normal outline-none focus:border-cyan-500"
              />
            </label>
            <p className="mt-3 text-xs text-slate-500">
              Orders are placed for the seeded demo customer; sign-in arrives in Phase 3.
            </p>
          </div>

          <div className="rounded-3xl bg-white p-6 shadow-sm">
            <h2 className="text-lg font-black text-slate-950">Payment method (test)</h2>
            <div className="mt-4 space-y-3">
              {PAYMENT_OPTIONS.map((option) => (
                <label
                  key={option.value}
                  className={`flex cursor-pointer items-start gap-3 rounded-2xl border p-4 ${
                    paymentMethod === option.value ? "border-cyan-500 bg-cyan-50" : "border-slate-200"
                  }`}
                >
                  <input
                    type="radio"
                    name="paymentMethod"
                    value={option.value}
                    checked={paymentMethod === option.value}
                    onChange={() => setPaymentMethod(option.value)}
                    className="mt-1"
                  />
                  <span>
                    <span className="block font-bold text-slate-950">{option.label}</span>
                    <span className="block text-sm text-slate-500">{option.hint}</span>
                  </span>
                </label>
              ))}
            </div>
            <label className="mt-5 flex cursor-pointer items-start gap-3 rounded-2xl border border-dashed border-amber-300 bg-amber-50 p-4">
              <input
                type="checkbox"
                checked={simulateFailure}
                onChange={(event) => setSimulateFailure(event.target.checked)}
                className="mt-1"
              />
              <span>
                <span className="block font-bold text-amber-900">Demo: simulate payment failure</span>
                <span className="block text-sm text-amber-800">
                  Makes the test payment fail so you can watch the saga cancel the order and release stock.
                  (Ignored for Cash on Delivery.)
                </span>
              </span>
            </label>
          </div>
        </section>

        <aside className="h-fit rounded-3xl bg-white p-6 shadow-sm">
          <h2 className="text-lg font-black text-slate-950">Order summary</h2>
          <ul className="mt-4 space-y-3">
            {items.map(({ product, quantity }) => (
              <li key={product.id} className="flex justify-between gap-4 text-sm">
                <span className="text-slate-700">
                  {product.name} <span className="text-slate-400">× {quantity}</span>
                </span>
                <span className="font-bold text-slate-950">{formatPrice(product.price * quantity, product.currency)}</span>
              </li>
            ))}
          </ul>
          <div className="mt-5 flex justify-between border-t border-slate-100 pt-4 text-lg font-black text-slate-950">
            <span>Total</span>
            <span>{formatPrice(subtotal)}</span>
          </div>
          <button
            type="button"
            onClick={placeOrder}
            disabled={placing}
            className="mt-5 w-full rounded-full bg-slate-950 py-3 font-bold text-white transition hover:bg-cyan-600 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {placing ? "Placing order…" : "Place order (test payment)"}
          </button>
          <p className="mt-3 text-center text-xs text-slate-500">
            You will see live status: Processing → Confirmed or Cancelled.
          </p>
        </aside>
      </div>
    </main>
  );
}
