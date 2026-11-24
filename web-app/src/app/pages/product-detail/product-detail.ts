import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { Router, RouterLink } from '@angular/router';
import { ProductPublicApi } from '../../core/api/product-api';
import { ApiError } from '../../core/api/api-error';
import { ProductDetail as ProductDetailModel, ProductSummary, Sku } from '../../core/api/product-types';
import { CartService, MAX_QTY_PER_ITEM } from '../../core/cart/cart.service';
import { NotifyService } from '../../core/notify.service';
import { ProductGrid } from '../../shared/product-grid';
import { PLACEHOLDER_IMAGE, PriceRangePipe, VndPipe, discountPercent } from '../../shared/format';

@Component({
  selector: 'app-product-detail',
  imports: [RouterLink, MatIconModule, MatTabsModule, ProductGrid, VndPipe, PriceRangePipe],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.scss',
})
export class ProductDetail {
  private readonly api = inject(ProductPublicApi);
  private readonly cart = inject(CartService);
  private readonly notify = inject(NotifyService);
  private readonly router = inject(Router);

  /** :slug trên URL (withComponentInputBinding) */
  readonly slug = input.required<string>();

  protected readonly product = signal<ProductDetailModel | null>(null);
  protected readonly loading = signal(true);
  protected readonly notFound = signal(false);
  protected readonly loadError = signal(false);
  protected readonly related = signal<ProductSummary[]>([]);

  /** attributeId -> valueId khách đang chọn */
  protected readonly selected = signal<Record<number, number>>({});
  protected readonly quantity = signal(1);
  protected readonly activeImage = signal<string | null>(null);
  protected readonly placeholder = PLACEHOLDER_IMAGE;
  protected readonly maxQty = MAX_QTY_PER_ITEM;

  protected readonly activeSkus = computed(() => this.product()?.skus.filter((s) => s.status === 'ACTIVE') ?? []);

  /** SKU khớp đủ mọi lựa chọn; sản phẩm không có biến thể thì lấy SKU duy nhất */
  protected readonly selectedSku = computed<Sku | null>(() => {
    const p = this.product();
    if (!p) return null;
    const skus = this.activeSkus();
    if (p.options.length === 0) return skus[0] ?? null;
    const sel = this.selected();
    return skus.find((s) => p.options.every((o) => s.attributes.some((a) => a.attributeId === o.attributeId && a.valueId === sel[o.attributeId]))) ?? null;
  });

  protected readonly discount = computed(() => {
    const sku = this.selectedSku();
    return sku ? discountPercent(sku.price, sku.compareAtPrice) : 0;
  });

  protected readonly gallery = computed(() => {
    const p = this.product();
    if (!p) return [];
    const urls = p.images.map((i) => i.url);
    // Ảnh riêng của các SKU (nếu chưa nằm trong danh sách ảnh)
    for (const s of p.skus) if (s.imageUrl && !urls.includes(s.imageUrl)) urls.push(s.imageUrl);
    return urls;
  });

  protected readonly mainImage = computed(() => this.activeImage() ?? this.gallery()[0] ?? PLACEHOLDER_IMAGE);

  /** Bảng thông số: gom giá trị thuộc tính theo từng loại */
  protected readonly specs = computed(() => {
    const p = this.product();
    if (!p) return [];
    const rows: { label: string; value: string }[] = [];
    if (p.brandName) rows.push({ label: 'Thương hiệu', value: p.brandName });
    rows.push({ label: 'Danh mục', value: p.categoryPath.map((c) => c.name).join(' › ') || p.categoryName });
    for (const o of p.options) rows.push({ label: o.attributeName, value: o.values.map((v) => v.value).join(', ') });
    const sku = this.selectedSku();
    if (sku) {
      rows.push({ label: 'Mã SKU', value: sku.skuCode });
      if (sku.weightGram) rows.push({ label: 'Khối lượng', value: `${sku.weightGram} g` });
    }
    return rows;
  });

  constructor() {
    // Tải lại khi đổi slug (bấm sản phẩm liên quan)
    effect(() => {
      const slug = this.slug();
      untracked(() => this.load(slug));
    });
    // Đổi SKU -> hiện ảnh riêng của SKU nếu có
    effect(() => {
      const img = this.selectedSku()?.imageUrl;
      if (img) this.activeImage.set(img);
    });
  }

  private load(slug: string): void {
    this.loading.set(true);
    this.notFound.set(false);
    this.loadError.set(false);
    this.product.set(null);
    this.activeImage.set(null);
    this.quantity.set(1);
    this.api.getBySlug(slug).subscribe({
      next: (p) => {
        this.product.set(p);
        // Chọn sẵn tổ hợp của SKU rẻ nhất
        const first = [...p.skus].filter((s) => s.status === 'ACTIVE').sort((a, b) => a.price - b.price)[0];
        this.selected.set(Object.fromEntries((first?.attributes ?? []).map((a) => [a.attributeId, a.valueId])));
        this.loading.set(false);
        this.loadRelated(p);
      },
      error: (err) => {
        this.loading.set(false);
        if (ApiError.from(err).status === 404) this.notFound.set(true);
        else {
          this.loadError.set(true);
          this.notify.error(err);
        }
      },
    });
  }

  private loadRelated(p: ProductDetailModel): void {
    this.api.search({ categoryId: p.categoryId, size: 6 }).subscribe({
      next: (page) => this.related.set(page.content.filter((r) => r.id !== p.id).slice(0, 5)),
      error: () => this.related.set([]),
    });
  }

  select(attributeId: number, valueId: number): void {
    this.selected.update((s) => ({ ...s, [attributeId]: valueId }));
  }

  /** Giá trị này có tạo được SKU đang bán khi giữ nguyên các lựa chọn khác không */
  isAvailable(attributeId: number, valueId: number): boolean {
    const p = this.product();
    if (!p) return false;
    const trial = { ...this.selected(), [attributeId]: valueId };
    return this.activeSkus().some((s) =>
      p.options.every((o) => {
        const want = trial[o.attributeId];
        return want === undefined || s.attributes.some((a) => a.attributeId === o.attributeId && a.valueId === want);
      }),
    );
  }

  changeQty(delta: number): void {
    this.quantity.update((q) => Math.max(1, Math.min(this.maxQty, q + delta)));
  }

  addToCart(goToCart = false): void {
    const p = this.product();
    const sku = this.selectedSku();
    if (!p || !sku) {
      this.notify.error('Vui lòng chọn đầy đủ phân loại sản phẩm');
      return;
    }
    this.cart.add(sku, { id: p.id, slug: p.slug, name: p.name, imageUrl: this.gallery()[0] ?? null }, this.quantity());
    if (goToCart) {
      this.router.navigate(['/cart']);
    } else {
      this.notify.success(`Đã thêm "${p.name} - ${sku.name}" vào giỏ hàng`);
    }
  }

  onImgError(event: Event): void {
    (event.target as HTMLImageElement).src = PLACEHOLDER_IMAGE;
  }
}
