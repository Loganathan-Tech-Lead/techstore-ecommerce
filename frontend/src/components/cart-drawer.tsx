"use client";

import Link from "next/link";
import { Trash2, X } from "lucide-react";
import { formatPrice } from "@/lib/api";
import { useCart } from "./cart-provider";

export function CartDrawer() {
  const { items, subtotal, isOpen, setOpen, remove, clear } = useCart();
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/60" role="dialog" aria-modal="true" aria-label="Shopping cart">
      <button type="button" aria-label="Close cart" className="absolute inset-0 h-full w-full cursor-default" onClick={() => setOpen(false)} />
      <aside className="absolute right-0 top-0 flex h-full w-full max-w-md flex-col bg-white shadow-2xl">
        <div className="flex items-center justify-between border-b p-5">
          <div>
            <h2 className="text-xl font-black text-slate-950">Your cart</h2>
            <p className="text-sm text-slate-500">Demo cart. Checkout uses test payments only.</p>
          </div>
          <button type="button" onClick={() => setOpen(false)} className="rounded-full bg-slate-100 p-2 hover:bg-slate-200">
            <X className="size-5" />
          </button>
        </div>
        <div className="flex-1 space-y-4 overflow-y-auto p-5">
          {items.length === 0 ? (
            <div className="rounded-3xl bg-slate-50 p-8 text-center text-slate-500">Your cart is empty.</div>
          ) : items.map(({ product, quantity }) => (
            <div key={product.id} className="flex gap-4 rounded-3xl border border-slate-200 p-4">
              <div className="min-w-0 flex-1">
                <p className="truncate font-bold text-slate-950">{product.name}</p>
                <p className="text-sm text-slate-500">{product.brand} · Qty {quantity}</p>
                <p className="mt-2 font-black text-slate-950">{formatPrice(product.price * quantity, product.currency)}</p>
              </div>
              <button type="button" onClick={() => remove(product.id)} className="self-start rounded-full bg-rose-50 p-2 text-rose-600 hover:bg-rose-100" aria-label={`Remove ${product.name}`}>
                <Trash2 className="size-4" />
              </button>
            </div>
          ))}
        </div>
        <div className="border-t p-5">
          <div className="mb-4 flex justify-between text-lg font-black">
            <span>Subtotal</span><span>{formatPrice(subtotal)}</span>
          </div>
          {items.length === 0 ? (
            <button type="button" disabled className="w-full rounded-full bg-slate-950 py-3 font-bold text-white opacity-40">
              Checkout
            </button>
          ) : (
            <Link
              href="/checkout"
              onClick={() => setOpen(false)}
              className="block w-full rounded-full bg-slate-950 py-3 text-center font-bold text-white transition hover:bg-cyan-600"
            >
              Go to checkout
            </Link>
          )}
          {items.length > 0 && (
            <button type="button" onClick={clear} className="mt-3 w-full text-sm font-semibold text-slate-500 hover:text-rose-600">
              Clear cart
            </button>
          )}
        </div>
      </aside>
    </div>
  );
}
