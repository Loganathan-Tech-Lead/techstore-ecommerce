import type { Category, Product } from "./types";

export const demoCategories: Category[] = [
  { id: "cat-laptops", slug: "laptops", name: "Laptops", description: "Work, study and creator laptops" },
  { id: "cat-audio", slug: "audio", name: "Audio", description: "Headphones, earbuds and speakers" },
  { id: "cat-accessories", slug: "accessories", name: "Accessories", description: "Keyboards, mice, monitors and essentials" },
  { id: "cat-wearables", slug: "wearables", name: "Wearables", description: "Smart watches and fitness devices" },
];

const now = "2026-12-18T00:00:00Z";

export const demoProducts: Product[] = [
  {
    id: "prod-1", sku: "LAP-AERO-14", slug: "aero-14-creator-laptop", name: "Aero 14 Creator Laptop", brand: "NovaBook",
    description: "14-inch 2.8K display, 32 GB RAM, 1 TB SSD and a lightweight aluminium body for developers and creators.",
    price: 89999, compareAtPrice: 104999, currency: "INR", stockQuantity: 18, inStock: true, rating: 4.8,
    imageUrl: "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[0], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-2", sku: "AUD-PULSE-X", slug: "pulse-x-noise-cancelling-headphones", name: "Pulse X Noise-Cancelling Headphones", brand: "Sonique",
    description: "Adaptive noise cancellation, 60-hour battery life, multipoint Bluetooth and clear call microphones.",
    price: 12999, compareAtPrice: 16999, currency: "INR", stockQuantity: 42, inStock: true, rating: 4.7,
    imageUrl: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[1], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-3", sku: "ACC-KEY-75", slug: "tactile-75-mechanical-keyboard", name: "Tactile 75 Mechanical Keyboard", brand: "KeyForge",
    description: "Hot-swappable switches, aluminium frame, tri-mode connectivity and a compact 75% layout.",
    price: 7499, compareAtPrice: 9999, currency: "INR", stockQuantity: 65, inStock: true, rating: 4.6,
    imageUrl: "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[2], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-4", sku: "ACC-MON-27", slug: "vision-27-4k-monitor", name: "Vision 27 4K Monitor", brand: "ClearView",
    description: "27-inch 4K IPS panel with 98% DCI-P3, USB-C docking and height-adjustable stand.",
    price: 32999, compareAtPrice: 39999, currency: "INR", stockQuantity: 24, inStock: true, rating: 4.8,
    imageUrl: "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[2], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-5", sku: "WEAR-FIT-S2", slug: "fit-s2-smart-watch", name: "Fit S2 Smart Watch", brand: "PulseFit",
    description: "AMOLED display, heart-rate and sleep tracking, dual-band GPS and 14-day battery life.",
    price: 9999, compareAtPrice: 13999, currency: "INR", stockQuantity: 80, inStock: true, rating: 4.5,
    imageUrl: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[3], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-6", sku: "AUD-ORBIT", slug: "orbit-room-speaker", name: "Orbit Room Speaker", brand: "Sonique",
    description: "Room-filling 360-degree sound, Wi-Fi streaming and voice-assistant support.",
    price: 15999, compareAtPrice: 19999, currency: "INR", stockQuantity: 31, inStock: true, rating: 4.6,
    imageUrl: "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[1], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-7", sku: "ACC-MOUSE-PRO", slug: "precision-pro-wireless-mouse", name: "Precision Pro Wireless Mouse", brand: "KeyForge",
    description: "Ergonomic shape, silent switches, 4K DPI sensor and USB-C fast charging.",
    price: 3999, compareAtPrice: 5499, currency: "INR", stockQuantity: 120, inStock: true, rating: 4.7,
    imageUrl: "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[2], createdAt: now, updatedAt: now,
  },
  {
    id: "prod-8", sku: "LAP-STUDY-15", slug: "study-15-everyday-laptop", name: "Study 15 Everyday Laptop", brand: "NovaBook",
    description: "15.6-inch display, 16 GB RAM, 512 GB SSD and all-day battery for students and home office.",
    price: 54999, compareAtPrice: 64999, currency: "INR", stockQuantity: 27, inStock: true, rating: 4.4,
    imageUrl: "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=1200&q=80",
    category: demoCategories[0], createdAt: now, updatedAt: now,
  },
];
