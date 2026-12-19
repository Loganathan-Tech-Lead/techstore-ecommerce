import Link from "next/link";

export default function NotFound() {
  return (
    <main className="mx-auto max-w-3xl px-4 py-24 text-center">
      <p className="text-sm font-black uppercase tracking-[0.25em] text-cyan-700">404</p>
      <h1 className="mt-4 text-4xl font-black">Product not found</h1>
      <p className="mt-4 text-slate-500">The page may have moved, or the demo product does not exist.</p>
      <Link href="/" className="mt-8 inline-flex rounded-full bg-slate-950 px-6 py-3 font-bold text-white">Browse products</Link>
    </main>
  );
}
