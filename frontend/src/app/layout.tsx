import type { Metadata } from "next";
import { CartDrawer } from "@/components/cart-drawer";
import { CartProvider } from "@/components/cart-provider";
import { Header } from "@/components/header";
import "./globals.css";

export const metadata: Metadata = {
  title: "TechStore — Electronics, reimagined",
  description: "A Spring Boot microservices and Next.js ecommerce learning portfolio by Loganathan.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en">
      <body>
        <CartProvider>
          <Header />
          {children}
          <CartDrawer />
          <footer className="border-t border-slate-200 bg-white">
            <div className="mx-auto flex max-w-7xl flex-col gap-2 px-4 py-8 text-sm text-slate-500 sm:px-6 lg:px-8">
              <p className="font-black text-slate-950">TechStore</p>
              <p>Next.js storefront · Spring Boot microservices · PostgreSQL · Kafka · Docker · Kubernetes · Azure</p>
              <p>Learning and portfolio project. Demo products and prices only.</p>
            </div>
          </footer>
        </CartProvider>
      </body>
    </html>
  );
}
