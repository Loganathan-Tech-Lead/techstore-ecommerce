"use client";

import Link from "next/link";
import { Search, ShoppingCart, Sparkles } from "lucide-react";
import { useCart } from "./cart-provider";

export function Header() {
  const { count, setOpen } = useCart();
  return (
    <header className="sticky top-0 z-40 border-b border-white/10 bg-slate-950/90 text-white backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center gap-4 px-4 py-3 sm:px-6 lg:px-8">
        <Link href="/" className="flex items-center gap-2 font-black tracking-tight">
          <span className="grid size-10 place-items-center rounded-2xl bg-cyan-400 text-slate-950">
            <Sparkles className="size-5" />
          </span>
          <span className="text-xl">TechStore</span>
        </Link>
        <form action="/" className="ml-auto hidden max-w-xl flex-1 items-center rounded-full bg-white/10 px-4 py-2 md:flex">
          <Search className="mr-2 size-4 text-slate-300" />
          <input
            name="search"
            placeholder="Search laptops, headphones, keyboards..."
            className="w-full bg-transparent text-sm outline-none placeholder:text-slate-400"
          />
        </form>
        <nav className="ml-auto hidden items-center gap-5 text-sm font-medium text-slate-200 lg:flex">
          <Link href="/?category=laptops" className="hover:text-cyan-300">Laptops</Link>
          <Link href="/?category=audio" className="hover:text-cyan-300">Audio</Link>
          <Link href="/?category=accessories" className="hover:text-cyan-300">Accessories</Link>
          <Link href="/orders" className="hover:text-cyan-300">My orders</Link>
        </nav>
        <button
          type="button"
          onClick={() => setOpen(true)}
          className="relative ml-auto rounded-full bg-cyan-400 px-4 py-2 text-sm font-bold text-slate-950 transition hover:bg-cyan-300 md:ml-0"
        >
          <span className="flex items-center gap-2"><ShoppingCart className="size-4" /> Cart</span>
          {count > 0 && (
            <span className="absolute -right-2 -top-2 grid size-6 place-items-center rounded-full bg-rose-500 text-xs text-white">
              {count}
            </span>
          )}
        </button>
      </div>
    </header>
  );
}
