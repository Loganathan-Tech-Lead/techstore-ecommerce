"use client";

import Image from "next/image";
import Link from "next/link";
import { ShoppingCart, Star } from "lucide-react";
import { formatPrice } from "@/lib/api";
import type { Product } from "@/lib/types";
import { useCart } from "./cart-provider";

export function ProductCard({ product }: { product: Product }) {
  const { add } = useCart();
  const discount = product.compareAtPrice
    ? Math.round((1 - product.price / product.compareAtPrice) * 100)
    : 0;

  return (
    <article className="group overflow-hidden rounded-[2rem] border border-slate-200 bg-white shadow-sm transition hover:-translate-y-1 hover:shadow-xl">
      <Link href={`/products/${product.slug}`} className="relative block aspect-[4/3] overflow-hidden bg-slate-100">
        {product.imageUrl ? (
          <Image
            src={product.imageUrl}
            alt={product.name}
            fill
            sizes="(min-width: 1024px) 25vw, (min-width: 640px) 50vw, 100vw"
            className="object-cover transition duration-500 group-hover:scale-105"
          />
        ) : (
          <div className="grid h-full place-items-center text-slate-400">No image</div>
        )}
        {discount > 0 && (
          <span className="absolute left-4 top-4 rounded-full bg-rose-500 px-3 py-1 text-xs font-black text-white">
            {discount}% OFF
          </span>
        )}
      </Link>
      <div className="space-y-3 p-5">
        <div className="flex items-center justify-between gap-3 text-xs font-bold uppercase tracking-wide text-cyan-700">
          <span>{product.category.name}</span>
          <span className="flex items-center gap-1 text-amber-500"><Star className="size-3.5 fill-current" />{product.rating.toFixed(1)}</span>
        </div>
        <Link href={`/products/${product.slug}`} className="block text-lg font-black leading-snug text-slate-950 hover:text-cyan-700">
          {product.name}
        </Link>
        <p className="line-clamp-2 min-h-10 text-sm leading-5 text-slate-500">{product.description}</p>
        <div className="flex items-end gap-2">
          <span className="text-xl font-black text-slate-950">{formatPrice(product.price, product.currency)}</span>
          {product.compareAtPrice && <span className="text-sm text-slate-400 line-through">{formatPrice(product.compareAtPrice, product.currency)}</span>}
        </div>
        <button
          type="button"
          disabled={!product.inStock}
          onClick={() => add(product)}
          className="flex w-full items-center justify-center gap-2 rounded-full bg-slate-950 py-3 text-sm font-bold text-white transition hover:bg-cyan-600 disabled:cursor-not-allowed disabled:opacity-40"
        >
          <ShoppingCart className="size-4" /> {product.inStock ? "Add to cart" : "Out of stock"}
        </button>
      </div>
    </article>
  );
}
