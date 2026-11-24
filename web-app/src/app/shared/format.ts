import { Pipe, PipeTransform } from '@angular/core';
import { Category } from '../core/api/product-types';

export const BRAND_NAME = 'United Deals';

const vnd = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 });

export function formatVnd(value: number | null | undefined): string {
  return value === null || value === undefined ? '—' : vnd.format(value);
}

/** {{ price | vnd }} -> 1.290.000 ₫ */
@Pipe({ name: 'vnd' })
export class VndPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    return formatVnd(value);
  }
}

/** Khoảng giá của sản phẩm: "1.290.000 ₫" hoặc "1.290.000 ₫ - 2.490.000 ₫" */
@Pipe({ name: 'priceRange' })
export class PriceRangePipe implements PipeTransform {
  transform(min: number | null | undefined, max: number | null | undefined): string {
    if (min === null || min === undefined) return 'Liên hệ';
    if (max === null || max === undefined || max === min) return formatVnd(min);
    return `${formatVnd(min)} - ${formatVnd(max)}`;
  }
}

export function discountPercent(price: number, compareAt: number | null | undefined): number {
  if (!compareAt || compareAt <= price) return 0;
  return Math.round((1 - price / compareAt) * 100);
}

/** Ảnh dự phòng khi sản phẩm chưa có ảnh (SVG inline, không cần file) */
export const PLACEHOLDER_IMAGE =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200"><rect width="200" height="200" fill="#f1f3f6"/>` +
      `<g fill="none" stroke="#c3c8d0" stroke-width="6" stroke-linejoin="round"><rect x="50" y="60" width="100" height="80" rx="10"/>` +
      `<path d="M58 128l30-30 22 22 14-14 18 22"/></g><circle cx="125" cy="85" r="9" fill="#c3c8d0"/></svg>`,
  );

/** Cây danh mục -> danh sách phẳng có độ sâu, dùng cho select / bảng */
export interface FlatCategory {
  category: Category;
  depth: number;
  label: string;
}

export function flattenCategories(tree: Category[], depth = 0, prefix = ''): FlatCategory[] {
  return tree.flatMap((c) => {
    const label = prefix ? `${prefix} › ${c.name}` : c.name;
    return [{ category: c, depth, label }, ...flattenCategories(c.children ?? [], depth + 1, label)];
  });
}

/** Tìm id của danh mục và mọi danh mục con */
export function findCategory(tree: Category[], id: number): Category | null {
  for (const c of tree) {
    if (c.id === id) return c;
    const found = findCategory(c.children ?? [], id);
    if (found) return found;
  }
  return null;
}

/** Icon minh họa cho danh mục chưa có ảnh, chọn theo slug */
export function categoryIcon(slug: string): string {
  const map: [RegExp, string][] = [
    [/dien-thoai|phone|mobile/, 'smartphone'],
    [/laptop|may-tinh|computer/, 'laptop_mac'],
    [/thoi-trang-nu|nu/, 'checkroom'],
    [/thoi-trang|fashion|ao|quan/, 'apparel'],
    [/dong-ho|watch/, 'watch'],
    [/tai-nghe|audio|loa/, 'headphones'],
    [/my-pham|cosmetic|lam-dep/, 'spa'],
    [/nha-cua|furniture|decor/, 'chair'],
    [/the-thao|sport/, 'sports_soccer'],
    [/sach|book/, 'menu_book'],
  ];
  return map.find(([re]) => re.test(slug))?.[1] ?? 'category';
}
