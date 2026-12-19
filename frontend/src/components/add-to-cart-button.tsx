"use client";

import { ShoppingCart } from "lucide-react";
import type { Product } from "@/lib/types";
import { useCart } from "./cart-provider";

export function AddToCartButton({ product }: { product: Product }) {
  const { add } = useCart();
  return (
    <button
      type="button"
      disabled={!product.inStock}
      onClick={() => add(product)}
      className="flex items-center justify-center gap-2 rounded-full bg-cyan-400 px-7 py-3.5 font-black text-slate-950 transition hover:bg-cyan-300 disabled:cursor-not-allowed disabled:opacity-40"
    >
      <ShoppingCart className="size-5" /> {product.inStock ? "Add to cart" : "Out of stock"}
    </button>
  );
}
