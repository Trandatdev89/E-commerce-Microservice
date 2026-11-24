import { Injectable, computed, effect, signal } from '@angular/core';
import { Sku } from '../api/product-types';

export interface CartItem {
  skuId: number;
  productId: number;
  slug: string;
  productName: string;
  skuName: string;
  imageUrl: string | null;
  price: number;
  compareAtPrice: number | null;
  quantity: number;
}

const STORAGE_KEY = 'cart';
export const MAX_QTY_PER_ITEM = 99;

function load(): CartItem[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as CartItem[]) : [];
  } catch {
    return [];
  }
}

/**
 * Giỏ hàng lưu ở localStorage.
 * TODO(cart-service): khi đăng nhập thì đồng bộ lên cart-service (Redis) để dùng được trên nhiều thiết bị.
 * Giá ở đây chỉ để hiển thị - giá thật luôn chốt lại ở backend (POST /product/private/purchase).
 */
@Injectable({ providedIn: 'root' })
export class CartService {
  readonly items = signal<CartItem[]>(load());

  readonly count = computed(() => this.items().reduce((sum, i) => sum + i.quantity, 0));
  readonly subtotal = computed(() => this.items().reduce((sum, i) => sum + i.price * i.quantity, 0));
  /** Tổng tiền tiết kiệm so với giá gốc */
  readonly savings = computed(() =>
    this.items().reduce((sum, i) => sum + Math.max(0, (i.compareAtPrice ?? i.price) - i.price) * i.quantity, 0),
  );

  constructor() {
    effect(() => {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(this.items()));
      } catch {
        /* bỏ qua khi trình duyệt chặn storage */
      }
    });
  }

  add(sku: Sku, product: { id: number; slug: string; name: string; imageUrl: string | null }, quantity = 1): void {
    this.items.update((items) => {
      const existing = items.find((i) => i.skuId === sku.id);
      if (existing) {
        return items.map((i) =>
          i.skuId === sku.id ? { ...i, quantity: Math.min(MAX_QTY_PER_ITEM, i.quantity + quantity) } : i,
        );
      }
      return [
        ...items,
        {
          skuId: sku.id,
          productId: product.id,
          slug: product.slug,
          productName: product.name,
          skuName: sku.name,
          imageUrl: sku.imageUrl ?? product.imageUrl,
          price: sku.price,
          compareAtPrice: sku.compareAtPrice,
          quantity: Math.min(MAX_QTY_PER_ITEM, quantity),
        },
      ];
    });
  }

  setQuantity(skuId: number, quantity: number): void {
    const qty = Math.max(1, Math.min(MAX_QTY_PER_ITEM, Math.floor(quantity) || 1));
    this.items.update((items) => items.map((i) => (i.skuId === skuId ? { ...i, quantity: qty } : i)));
  }

  remove(skuId: number): void {
    this.items.update((items) => items.filter((i) => i.skuId !== skuId));
  }

  clear(): void {
    this.items.set([]);
  }

  /**
   * Cập nhật giá mới nhất từ backend, bỏ các SKU đã ngừng bán.
   * Trả về số dòng bị thay đổi / bị bỏ để báo cho khách.
   */
  syncWith(latest: Sku[]): { changed: number; removed: number } {
    const map = new Map(latest.map((s) => [s.id, s]));
    let changed = 0;
    let removed = 0;
    this.items.update((items) =>
      items.flatMap((item) => {
        const sku = map.get(item.skuId);
        if (!sku || sku.status !== 'ACTIVE') {
          removed++;
          return [];
        }
        if (sku.price !== item.price || sku.compareAtPrice !== item.compareAtPrice) {
          changed++;
          return [{ ...item, price: sku.price, compareAtPrice: sku.compareAtPrice, skuName: sku.name }];
        }
        return [item];
      }),
    );
    return { changed, removed };
  }
}
