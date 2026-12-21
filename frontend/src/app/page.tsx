import Link from "next/link";
import { ArrowRight, Boxes, Cloud, Database, Search, ShieldCheck, Truck } from "lucide-react";
import { ProductCard } from "@/components/product-card";
import { getCategories, getProducts } from "@/lib/api";

type HomeProps = {
  searchParams: Promise<{ search?: string; category?: string }>;
};

export default async function Home({ searchParams }: HomeProps) {
  const { search = "", category = "" } = await searchParams;
  const [{ categories }, { page, source }] = await Promise.all([
    getCategories(),
    getProducts(search, category),
  ]);

  return (
    <main>
      <section className="overflow-hidden bg-slate-950 text-white">
        <div className="mx-auto grid max-w-7xl gap-10 px-4 py-16 sm:px-6 lg:grid-cols-[1.15fr_0.85fr] lg:px-8 lg:py-24">
          <div>
            <span className="inline-flex rounded-full border border-cyan-400/40 bg-cyan-400/10 px-4 py-1.5 text-xs font-black uppercase tracking-[0.2em] text-cyan-300">
              Phase 2 · Checkout + Kafka order saga
            </span>
            <h1 className="mt-6 max-w-3xl text-5xl font-black leading-[0.95] tracking-tight sm:text-6xl lg:text-7xl">
              Electronics for work, play and everything next.
            </h1>
            <p className="mt-6 max-w-2xl text-lg leading-8 text-slate-300">
              A production-style ecommerce portfolio built with Next.js, Spring Boot microservices,
              PostgreSQL, Kafka, Docker, Kubernetes and Azure CI/CD.
            </p>
            <form action="/" className="mt-8 flex max-w-2xl items-center rounded-full bg-white p-2 text-slate-950 shadow-2xl">
              <Search className="ml-3 size-5 text-slate-400" />
              <input name="search" defaultValue={search} placeholder="Try “keyboard” or “headphones”" className="min-w-0 flex-1 px-3 py-2 outline-none" />
              <button className="rounded-full bg-slate-950 px-5 py-2.5 text-sm font-bold text-white hover:bg-cyan-600">Search</button>
            </form>
            <div className="mt-8 flex flex-wrap gap-3 text-sm text-slate-300">
              <span className="flex items-center gap-2"><Truck className="size-4 text-cyan-300" /> Fast demo delivery</span>
              <span className="flex items-center gap-2"><ShieldCheck className="size-4 text-cyan-300" /> Secure checkout roadmap</span>
              <span className="flex items-center gap-2"><Cloud className="size-4 text-cyan-300" /> Azure-ready architecture</span>
            </div>
          </div>
          <div className="grid content-center gap-4">
            {[
              ["Next.js storefront", "Server-rendered catalog, SEO-ready product pages and a responsive cart."],
              ["Spring Boot services", "API Gateway, Catalog Service and Customer Service with PostgreSQL and Flyway."],
              ["Cloud roadmap", "Kafka events, Docker, Kubernetes, Azure Pipelines and AKS in later phases."],
            ].map(([title, text]) => (
              <div key={title} className="rounded-[2rem] border border-white/10 bg-white/[0.06] p-6 backdrop-blur">
                <h2 className="font-black">{title}</h2>
                <p className="mt-2 text-sm leading-6 text-slate-300">{text}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div>
            <p className="text-sm font-black uppercase tracking-[0.2em] text-cyan-700">Catalog</p>
            <h2 className="mt-2 text-3xl font-black tracking-tight text-slate-950">
              {category ? categories.find((item) => item.slug === category)?.name ?? "Products" : "Featured products"}
            </h2>
            <p className="mt-2 text-sm text-slate-500">
              {page.totalElements} product{page.totalElements === 1 ? "" : "s"} · Data source: {source === "api" ? "Spring Boot Catalog API" : "built-in demo fallback"}
            </p>
          </div>
          {(search || category) && (
            <Link href="/" className="flex items-center gap-2 rounded-full bg-slate-950 px-4 py-2 text-sm font-bold text-white">
              Clear filters <ArrowRight className="size-4" />
            </Link>
          )}
        </div>

        <div className="mt-7 flex flex-wrap gap-2">
          <Link href="/" className={`rounded-full px-4 py-2 text-sm font-bold ${!category ? "bg-slate-950 text-white" : "bg-white text-slate-600 ring-1 ring-slate-200"}`}>All</Link>
          {categories.map((item) => (
            <Link
              key={item.id}
              href={`/?category=${item.slug}${search ? `&search=${encodeURIComponent(search)}` : ""}`}
              className={`rounded-full px-4 py-2 text-sm font-bold ${category === item.slug ? "bg-slate-950 text-white" : "bg-white text-slate-600 ring-1 ring-slate-200"}`}
            >
              {item.name}
            </Link>
          ))}
        </div>

        {page.content.length === 0 ? (
          <div className="mt-10 rounded-[2rem] bg-white p-12 text-center ring-1 ring-slate-200">
            <Boxes className="mx-auto size-10 text-slate-300" />
            <h3 className="mt-4 text-xl font-black">No products found</h3>
            <p className="mt-2 text-slate-500">Try another search or category.</p>
          </div>
        ) : (
          <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {page.content.map((product) => <ProductCard key={product.id} product={product} />)}
          </div>
        )}

        <div className="mt-14 grid gap-4 rounded-[2rem] bg-slate-950 p-6 text-white md:grid-cols-3 md:p-8">
          <div><Database className="size-7 text-cyan-300" /><h3 className="mt-3 font-black">Database per service</h3><p className="mt-2 text-sm leading-6 text-slate-300">Catalog and customer data are separated from day one.</p></div>
          <div><Boxes className="size-7 text-cyan-300" /><h3 className="mt-3 font-black">Microservice boundaries</h3><p className="mt-2 text-sm leading-6 text-slate-300">Gateway, catalog and customer services can scale independently.</p></div>
          <div><Cloud className="size-7 text-cyan-300" /><h3 className="mt-3 font-black">Portfolio-ready</h3><p className="mt-2 text-sm leading-6 text-slate-300">Architecture decisions, tests, Docker and CI/CD are part of the project.</p></div>
        </div>
      </section>
    </main>
  );
}
