export type Category = {
  id: string;
  slug: string;
  name: string;
  description: string | null;
};

export type Product = {
  id: string;
  sku: string;
  slug: string;
  name: string;
  brand: string;
  description: string;
  price: number;
  compareAtPrice: number | null;
  currency: string;
  stockQuantity: number;
  inStock: boolean;
  rating: number;
  imageUrl: string | null;
  category: Category;
  createdAt: string;
  updatedAt: string;
};

export type OrderStatus = "PENDING" | "CONFIRMED" | "CANCELLED";
export type PaymentMethod = "UPI_TEST" | "CARD_TEST" | "COD";

export type OrderItem = {
  sku: string;
  name: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
};

export type Order = {
  id: string;
  customerId: string;
  status: OrderStatus;
  paymentMethod: PaymentMethod;
  totalAmount: number;
  currency: string;
  failureReason: string | null;
  items: OrderItem[];
  createdAt: string;
  updatedAt: string;
};

export type ProductPage = {
  content: Product[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};
