import Image from "next/image";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ArrowLeft, CheckCircle2, Star, Truck } from "lucide-react";
import { AddToCartButton } from "@/components/add-to-cart-button";
import { formatPrice, getProduct } from "@/lib/api";

type ProductPageProps = { params: Promise<{ slug: string }> };

export async function generateMetadata({ params }: ProductPageProps) {
  const { slug } = await params;
  const { product } = await getProduct(slug);
  return {
    title: product ? `${product.name} | TechStore` : "Product | TechStore",
    description: product?.description,
  };
}

export default async function ProductPage({ params }: ProductPageProps) {
  const { slug } = await params;
  const { product, source } = await getProduct(slug);
  if (!product) notFound();

  return (
    <main className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <Link href="/" className="inline-flex items-center gap-2 text-sm font-bold text-slate-500 hover:text-cyan-700">
        <ArrowLeft className="size-4" /> Back to products
      </Link>
      <div className="mt-6 grid gap-10 lg:grid-cols-2">
        <div className="relative aspect-[4/3] overflow-hidden rounded-[2rem] bg-slate-100 shadow-sm">
          {product.imageUrl && (
            <Image src={product.imageUrl} alt={product.name} fill priority sizes="(min-width: 1024px) 50vw, 100vw" className="object-cover" />
          )}
        </div>
        <section className="rounded-[2rem] bg-white p-7 shadow-sm ring-1 ring-slate-200 sm:p-9">
          <p className="text-sm font-black uppercase tracking-[0.2em] text-cyan-700">{product.brand} · {product.category.name}</p>
          <h1 className="mt-3 text-4xl font-black tracking-tight text-slate-950">{product.name}</h1>
          <div className="mt-4 flex items-center gap-2 text-sm font-bold text-slate-600">
            <Star className="size-4 fill-amber-400 text-amber-400" /> {product.rating.toFixed(1)} rating
            <span className="text-slate-300">|</span> SKU {product.sku}
          </div>
          <p className="mt-6 text-lg leading-8 text-slate-600">{product.description}</p>
          <div className="mt-7 flex flex-wrap items-end gap-3">
            <span className="text-4xl font-black text-slate-950">{formatPrice(product.price, product.currency)}</span>
            {product.compareAtPrice && <span className="pb-1 text-lg text-slate-400 line-through">{formatPrice(product.compareAtPrice, product.currency)}</span>}
          </div>
          <div className="mt-6 space-y-3 text-sm text-slate-600">
            <p className="flex items-center gap-2"><CheckCircle2 className="size-4 text-emerald-500" /> {product.inStock ? `${product.stockQuantity} available in demo stock` : "Currently out of stock"}</p>
            <p className="flex items-center gap-2"><Truck className="size-4 text-cyan-600" /> Delivery and returns flow arrives with order service</p>
            <p>Data source: {source === "api" ? "Spring Boot Catalog API" : "built-in demo fallback"}</p>
          </div>
          <div className="mt-8"><AddToCartButton product={product} /></div>
        </section>
      </div>
    </main>
  );
}
