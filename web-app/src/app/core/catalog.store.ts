import { Injectable, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { flattenCategories } from '../shared/format';
import { ProductPublicApi } from './api/product-api';
import { Attribute, Brand, Category } from './api/product-types';

/**
 * Cache dữ liệu danh mục dùng chung (cây danh mục, thương hiệu, thuộc tính) cho header, bộ lọc, trang chủ.
 * Dữ liệu này ít đổi nên chỉ tải 1 lần mỗi phiên, gọi reload() khi cần làm mới.
 */
@Injectable({ providedIn: 'root' })
export class CatalogStore {
  private readonly api = inject(ProductPublicApi);

  readonly categories = signal<Category[]>([]);
  readonly brands = signal<Brand[]>([]);
  readonly attributes = signal<Attribute[]>([]);
  readonly loaded = signal(false);
  readonly error = signal(false);

  readonly flatCategories = computed(() => flattenCategories(this.categories()));

  private loading = false;

  load(): void {
    if (this.loaded() || this.loading) return;
    this.reload();
  }

  reload(): void {
    this.loading = true;
    forkJoin({
      categories: this.api.categoryTree(),
      brands: this.api.brands(),
      attributes: this.api.attributes(),
    }).subscribe({
      next: ({ categories, brands, attributes }) => {
        this.categories.set(categories);
        this.brands.set(brands);
        this.attributes.set(attributes);
        this.loaded.set(true);
        this.error.set(false);
        this.loading = false;
      },
      error: () => {
        this.error.set(true);
        this.loading = false;
      },
    });
  }

  categoryName(id: number | null | undefined): string | null {
    if (!id) return null;
    return this.flatCategories().find((f) => f.category.id === id)?.category.name ?? null;
  }
}
