import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, ParamMap, Params, Router, RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap, tap } from 'rxjs';
import { ProductPublicApi } from '../../core/api/product-api';
import { Category, PageResponse, ProductQuery, ProductSort, ProductSummary } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';
import { ProductGrid } from '../../shared/product-grid';

const PAGE_SIZE = 20;

const num = (v: string | null) => (v !== null && v !== '' && !isNaN(+v) ? +v : undefined);

/** Đọc bộ lọc từ query string -> URL chia sẻ được, bấm Back vẫn giữ bộ lọc */
function toQuery(params: ParamMap): ProductQuery {
  return {
    keyword: params.get('keyword') ?? undefined,
    categoryId: num(params.get('categoryId')),
    brandId: num(params.get('brandId')),
    minPrice: num(params.get('minPrice')),
    maxPrice: num(params.get('maxPrice')),
    attributeValueIds: params.getAll('attributeValueIds').map(Number).filter((n) => !isNaN(n)),
    sort: (params.get('sort') as ProductSort) ?? 'NEWEST',
    page: num(params.get('page')) ?? 0,
    size: PAGE_SIZE,
  };
}

@Component({
  selector: 'app-products',
  imports: [RouterLink, FormsModule, MatIconModule, MatCheckboxModule, MatSelectModule, MatPaginatorModule, ProductGrid],
  templateUrl: './products.html',
  styleUrl: './products.scss',
})
export class Products {
  private readonly api = inject(ProductPublicApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);
  protected readonly catalog = inject(CatalogStore);

  protected readonly sorts: { value: ProductSort; label: string }[] = [
    { value: 'NEWEST', label: 'Mới nhất' },
    { value: 'PRICE_ASC', label: 'Giá thấp → cao' },
    { value: 'PRICE_DESC', label: 'Giá cao → thấp' },
    { value: 'NAME_ASC', label: 'Tên A → Z' },
  ];

  protected readonly pricePresets = [
    { label: 'Dưới 1 triệu', max: 1_000_000 },
    { label: '1 - 5 triệu', min: 1_000_000, max: 5_000_000 },
    { label: '5 - 15 triệu', min: 5_000_000, max: 15_000_000 },
    { label: 'Trên 15 triệu', min: 15_000_000 },
  ];

  protected readonly query = toSignal(this.route.queryParamMap.pipe(map(toQuery)), { requireSync: true });

  protected readonly loading = signal(true);
  protected readonly result = toSignal(
    this.route.queryParamMap.pipe(
      map(toQuery),
      tap(() => this.loading.set(true)),
      switchMap((q) =>
        this.api.search(q).pipe(
          catchError((err) => {
            this.notify.error(err);
            return of<PageResponse<ProductSummary> | null>(null);
          }),
        ),
      ),
      tap(() => this.loading.set(false)),
      startWith(null),
    ),
  );

  // Ô nhập khoảng giá (chỉ áp dụng khi bấm "Áp dụng")
  protected readonly minPriceInput = signal<number | null>(null);
  protected readonly maxPriceInput = signal<number | null>(null);

  protected readonly selectedCategory = computed(() => {
    const id = this.query().categoryId;
    return id ? (this.catalog.flatCategories().find((f) => f.category.id === id) ?? null) : null;
  });

  protected readonly title = computed(() => {
    const q = this.query();
    if (q.keyword) return `Kết quả cho "${q.keyword}"`;
    return this.selectedCategory()?.category.name ?? 'Tất cả sản phẩm';
  });

  /** Có đang lọc gì không (để hiện nút "Xóa bộ lọc") */
  protected readonly hasFilter = computed(() => {
    const q = this.query();
    return !!(q.keyword || q.categoryId || q.brandId || q.minPrice !== undefined || q.maxPrice !== undefined || q.attributeValueIds?.length);
  });

  constructor() {
    // Điền sẵn ô giá theo URL
    this.route.queryParamMap.subscribe((p) => {
      this.minPriceInput.set(num(p.get('minPrice')) ?? null);
      this.maxPriceInput.set(num(p.get('maxPrice')) ?? null);
    });
  }

  /** Cập nhật query string, mọi thay đổi bộ lọc đều quay về trang 0 */
  private update(patch: Params, resetPage = true): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...patch, ...(resetPage ? { page: null } : {}) },
      queryParamsHandling: 'merge',
    });
  }

  selectCategory(cat: Category | null): void {
    this.update({ categoryId: cat?.id ?? null });
  }

  selectBrand(id: number | null): void {
    this.update({ brandId: this.query().brandId === id ? null : id });
  }

  toggleAttributeValue(id: number): void {
    const current = this.query().attributeValueIds ?? [];
    const next = current.includes(id) ? current.filter((v) => v !== id) : [...current, id];
    this.update({ attributeValueIds: next.length ? next : null });
  }

  applyPrice(min?: number | null, max?: number | null): void {
    this.update({ minPrice: min ?? null, maxPrice: max ?? null });
  }

  isPreset(p: { min?: number; max?: number }): boolean {
    const q = this.query();
    return q.minPrice === p.min && q.maxPrice === p.max;
  }

  changeSort(sort: ProductSort): void {
    this.update({ sort });
  }

  onPage(e: PageEvent): void {
    this.update({ page: e.pageIndex || null }, false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  clearFilters(): void {
    this.router.navigate([], { relativeTo: this.route, queryParams: { sort: this.query().sort } });
  }
}
