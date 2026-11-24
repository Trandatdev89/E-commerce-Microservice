import { Component, OnInit, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { ProductAdminApi, ProductPublicApi } from '../../core/api/product-api';
import { Attribute, Brand, ProductDetail, ProductStatus, Sku } from '../../core/api/product-types';
import { NotifyService } from '../../core/notify.service';
import { FlatCategory, PLACEHOLDER_IMAGE, PriceRangePipe, VndPipe, flattenCategories } from '../../shared/format';
import { STATUS_LABEL } from '../products/admin-products';

@Component({
  selector: 'app-admin-product-edit',
  imports: [
    ReactiveFormsModule,
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatTableModule,
    MatTooltipModule,
    MatProgressBarModule,
    VndPipe,
    PriceRangePipe,
  ],
  templateUrl: './admin-product-edit.html',
  styleUrls: ['../admin-common.scss', './admin-product-edit.scss'],
})
export class AdminProductEdit implements OnInit {
  private readonly api = inject(ProductAdminApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);
  private readonly publicApi = inject(ProductPublicApi);
  private readonly fb = inject(NonNullableFormBuilder);

  /** :id trên URL - "new" là tạo mới */
  readonly id = input.required<string>();

  protected readonly isNew = computed(() => this.id() === 'new');
  protected readonly product = signal<ProductDetail | null>(null);
  protected readonly categories = signal<FlatCategory[]>([]);
  protected readonly brands = signal<Brand[]>([]);
  protected readonly attributes = signal<Attribute[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly statusLabel = STATUS_LABEL;
  protected readonly placeholder = PLACEHOLDER_IMAGE;
  protected readonly skuColumns = ['name', 'code', 'price', 'attributes', 'status', 'actions'];

  // ---- thông tin chung
  protected readonly infoForm = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    description: [''],
    categoryId: this.fb.control<number | null>(null, Validators.required),
    brandId: this.fb.control<number | null>(null),
  });

  // ---- SKU
  protected readonly editingSkuId = signal<number | null>(null);
  protected readonly skuForm = this.fb.group({
    skuCode: ['', [Validators.required, Validators.maxLength(64)]],
    name: ['', Validators.required],
    price: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    compareAtPrice: this.fb.control<number | null>(null, Validators.min(0)),
    weightGram: this.fb.control<number | null>(null, Validators.min(0)),
  });
  /** attributeId -> valueId đang chọn cho SKU */
  protected readonly skuValues = signal<Record<number, number | null>>({});

  // ---- ảnh
  protected imageUrl = '';
  protected imageSkuId: number | null = null;

  ngOnInit(): void {
    forkJoin({
      tree: this.api.categoryTree(),
      brands: this.api.brands(),
      attributes: this.api.attributes(),
    }).subscribe({
      next: ({ tree, brands, attributes }) => {
        this.categories.set(flattenCategories(tree));
        this.brands.set(brands);
        this.attributes.set(attributes.filter((a) => a.isActive));
      },
      // SELLER không gọi được API danh mục quản trị (chỉ ADMIN) -> dùng dữ liệu public
      error: () =>
        forkJoin({
          tree: this.publicApi.categoryTree(),
          brands: this.publicApi.brands(),
          attributes: this.publicApi.attributes(),
        }).subscribe(({ tree, brands, attributes }) => {
          this.categories.set(flattenCategories(tree));
          this.brands.set(brands);
          this.attributes.set(attributes);
        }),
    });
  }

  constructor() {
    // Router dùng lại component khi /admin/products/new -> /admin/products/12, nên theo dõi id thay vì ngOnInit
    effect(() => {
      const id = this.id();
      untracked(() => {
        this.editSku(null);
        if (id === 'new') {
          this.product.set(null);
          this.infoForm.reset({ name: '', description: '', categoryId: null, brandId: null });
        } else {
          this.load();
        }
      });
    });
  }

  private load(): void {
    this.loading.set(true);
    this.api
      .get(+this.id())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (p) => this.setProduct(p),
        error: (err) => this.notify.error(err),
      });
  }

  private setProduct(p: ProductDetail): void {
    this.product.set(p);
    this.infoForm.reset({
      name: p.name,
      description: p.description ?? '',
      categoryId: p.categoryId,
      brandId: p.brandId,
    });
  }

  // ---------------------------------------------------------------- thông tin

  saveInfo(): void {
    if (this.infoForm.invalid) {
      this.infoForm.markAllAsTouched();
      return;
    }
    const v = this.infoForm.getRawValue();
    const payload = { name: v.name.trim(), description: v.description || null, categoryId: v.categoryId!, brandId: v.brandId };
    this.saving.set(true);
    const call$ = this.isNew() ? this.api.create(payload) : this.api.update(this.product()!.id, payload);
    call$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (p) => {
        this.notify.success(this.isNew() ? 'Đã tạo sản phẩm, hãy thêm SKU' : 'Đã lưu thông tin sản phẩm');
        if (this.isNew()) {
          this.router.navigate(['/admin/products', p.id], { replaceUrl: true });
        } else {
          this.setProduct(p);
        }
      },
      error: (err) => this.notify.error(err),
    });
  }

  changeStatus(status: ProductStatus): void {
    const p = this.product();
    if (!p || p.status === status) return;
    this.api.changeStatus(p.id, status).subscribe({
      next: (updated) => {
        this.setProduct(updated);
        this.notify.success(`Đã chuyển sang "${STATUS_LABEL[status].label}"`);
      },
      error: (err) => {
        this.notify.error(err);
        // trả toggle về trạng thái cũ
        this.product.set({ ...p });
      },
    });
  }

  // ---------------------------------------------------------------- SKU

  editSku(sku: Sku | null): void {
    this.editingSkuId.set(sku?.id ?? null);
    this.skuForm.reset({
      skuCode: sku?.skuCode ?? '',
      name: sku?.name ?? '',
      price: sku?.price ?? null,
      compareAtPrice: sku?.compareAtPrice ?? null,
      weightGram: sku?.weightGram ?? null,
    });
    const values: Record<number, number | null> = {};
    for (const a of sku?.attributes ?? []) values[a.attributeId] = a.valueId;
    this.skuValues.set(values);
  }

  setSkuValue(attributeId: number, valueId: number | null): void {
    this.skuValues.update((v) => ({ ...v, [attributeId]: valueId }));
  }

  /** Gợi ý tên + mã SKU từ các giá trị thuộc tính, vd "Đen / 256GB", "IP15-DEN-256GB" */
  suggestSkuName(): void {
    const picked = this.attributes()
      .map((a) => a.values.find((v) => v.id === this.skuValues()[a.id]))
      .filter((v) => !!v);
    if (!picked.length) return;
    this.skuForm.controls.name.setValue(picked.map((v) => v!.value).join(' / '));
    if (!this.skuForm.controls.skuCode.value) {
      const base = (this.product()?.slug ?? 'SKU').split('-').slice(0, 2).join('-');
      const code = [base, ...picked.map((v) => v!.value)]
        .join('-')
        .normalize('NFD')
        .replace(/[̀-ͯ]/g, '')
        .replace(/đ/gi, 'd')
        .replace(/[^a-zA-Z0-9-]/g, '')
        .toUpperCase();
      this.skuForm.controls.skuCode.setValue(code.slice(0, 64));
    }
  }

  saveSku(): void {
    const p = this.product();
    if (!p) return;
    if (this.skuForm.invalid) {
      this.skuForm.markAllAsTouched();
      return;
    }
    const v = this.skuForm.getRawValue();
    const payload = {
      skuCode: v.skuCode.trim(),
      name: v.name.trim(),
      price: v.price!,
      compareAtPrice: v.compareAtPrice || null,
      weightGram: v.weightGram || null,
      attributeValueIds: Object.values(this.skuValues()).filter((id): id is number => !!id),
    };
    const editing = this.editingSkuId();
    const call$ = editing ? this.api.updateSku(editing, payload) : this.api.createSku(p.id, payload);
    call$.subscribe({
      next: () => {
        this.notify.success(editing ? 'Đã cập nhật SKU' : 'Đã thêm SKU');
        this.editSku(null);
        this.load();
      },
      error: (err) => this.notify.error(err),
    });
  }

  toggleSku(sku: Sku): void {
    const next = sku.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
    this.api.changeSkuStatus(sku.id, next).subscribe({
      next: () => {
        this.notify.success(next === 'ACTIVE' ? 'Đã mở bán SKU' : 'Đã ngừng bán SKU');
        this.load();
      },
      error: (err) => this.notify.error(err),
    });
  }

  skuAttrText(sku: Sku): string {
    return sku.attributes.map((a) => `${a.attributeName}: ${a.value}`).join(' · ') || '—';
  }

  // ---------------------------------------------------------------- ảnh

  addImage(): void {
    const p = this.product();
    const url = this.imageUrl.trim();
    if (!p || !url) return;
    this.api.addImage(p.id, { url, skuId: this.imageSkuId, sortOrder: p.images.length }).subscribe({
      next: () => {
        this.imageUrl = '';
        this.imageSkuId = null;
        this.notify.success('Đã thêm ảnh');
        this.load();
      },
      error: (err) => this.notify.error(err),
    });
  }

  deleteImage(imageId: number): void {
    const p = this.product();
    if (!p || !confirm('Xóa ảnh này?')) return;
    this.api.deleteImage(p.id, imageId).subscribe({
      next: () => {
        this.notify.success('Đã xóa ảnh');
        this.load();
      },
      error: (err) => this.notify.error(err),
    });
  }

  skuName(skuId: number | null): string {
    return skuId ? (this.product()?.skus.find((s) => s.id === skuId)?.name ?? `SKU #${skuId}`) : 'Ảnh chung';
  }

  onImgError(event: Event): void {
    (event.target as HTMLImageElement).src = PLACEHOLDER_IMAGE;
  }
}
