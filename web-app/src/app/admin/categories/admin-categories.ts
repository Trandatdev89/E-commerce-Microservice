import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ProductAdminApi } from '../../core/api/product-api';
import { Category } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';
import { FlatCategory, categoryIcon, flattenCategories } from '../../shared/format';

/** Lấy id của danh mục và mọi danh mục con (không được chọn làm cha của chính nó) */
function descendantIds(c: Category): number[] {
  return [c.id, ...(c.children ?? []).flatMap(descendantIds)];
}

@Component({
  selector: 'app-admin-categories',
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
  ],
  template: `
    <div class="admin-page">
      <div class="admin-head">
        <div>
          <h1>Danh mục</h1>
          <p class="muted">Danh mục dạng cây cha - con. Ẩn danh mục thay vì xóa vì sản phẩm cũ còn tham chiếu.</p>
        </div>
        <button mat-flat-button (click)="edit(null)"><mat-icon>add</mat-icon> Thêm danh mục</button>
      </div>

      <div class="split">
        <section class="panel">
          <h2><mat-icon>account_tree</mat-icon> Cây danh mục</h2>
          @for (f of flat(); track f.category.id) {
            <div class="tree-row" [class.inactive]="!f.category.isActive" [class.on]="editing()?.id === f.category.id"
              [style.padding-left.px]="12 + f.depth * 28">
              <mat-icon class="muted">{{ f.depth ? 'subdirectory_arrow_right' : icon(f.category.slug) }}</mat-icon>
              <span class="grow">
                <strong>{{ f.category.name }}</strong>
                <small class="muted">/{{ f.category.slug }} · thứ tự {{ f.category.sortOrder }}</small>
              </span>
              @if (!f.category.isActive) {
                <span class="badge badge-gray">Đã ẩn</span>
              }
              <button mat-icon-button (click)="addChild(f.category)" matTooltip="Thêm danh mục con"><mat-icon>add</mat-icon></button>
              <button mat-icon-button (click)="edit(f.category)" matTooltip="Sửa"><mat-icon>edit</mat-icon></button>
              @if (f.category.isActive) {
                <button mat-icon-button (click)="deactivate(f.category)" matTooltip="Ẩn"><mat-icon>visibility_off</mat-icon></button>
              }
            </div>
          } @empty {
            <p class="muted">Chưa có danh mục</p>
          }
        </section>

        <section class="panel">
          <h2><mat-icon>{{ editing() ? 'edit' : 'add' }}</mat-icon> {{ editing() ? 'Sửa: ' + editing()!.name : 'Thêm danh mục' }}</h2>
          <form [formGroup]="form" (ngSubmit)="save()">
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Tên danh mục</mat-label>
              <input matInput formControlName="name" />
              <mat-error>Bắt buộc, tối đa 150 ký tự</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Danh mục cha</mat-label>
              <mat-select formControlName="parentId">
                <mat-option [value]="null">— Danh mục gốc —</mat-option>
                @for (f of parentOptions(); track f.category.id) {
                  <mat-option [value]="f.category.id">{{ f.label }}</mat-option>
                }
              </mat-select>
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>URL ảnh</mat-label>
              <input matInput formControlName="imageUrl" placeholder="https://..." />
              <mat-hint>TODO file-service</mat-hint>
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Thứ tự hiển thị</mat-label>
              <input matInput type="number" min="0" formControlName="sortOrder" />
            </mat-form-field>
            <mat-slide-toggle formControlName="isActive">Hiển thị</mat-slide-toggle>
            <div class="form-actions">
              @if (editing()) {
                <button mat-button type="button" (click)="edit(null)">Hủy</button>
              }
              <button mat-flat-button type="submit"><mat-icon>save</mat-icon> Lưu</button>
            </div>
          </form>
        </section>
      </div>
    </div>
  `,
  styleUrl: '../admin-common.scss',
  styles: `
    .tree-row {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 6px 8px 6px 12px;
      border-radius: 8px;
    }
    .tree-row:hover,
    .tree-row.on {
      background: var(--page-bg);
    }
    .grow {
      flex: 1;
      min-width: 0;
    }
    .grow strong,
    .grow small {
      display: block;
    }
  `,
})
export class AdminCategories implements OnInit {
  private readonly api = inject(ProductAdminApi);
  private readonly notify = inject(NotifyService);
  private readonly catalog = inject(CatalogStore);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly tree = signal<Category[]>([]);
  protected readonly flat = computed<FlatCategory[]>(() => flattenCategories(this.tree()));
  protected readonly editing = signal<Category | null>(null);
  protected readonly icon = categoryIcon;

  /** Không cho chọn cha là chính nó hoặc danh mục con của nó (backend cũng kiểm tra) */
  protected readonly parentOptions = computed(() => {
    const e = this.editing();
    const banned = e ? descendantIds(e) : [];
    return this.flat().filter((f) => !banned.includes(f.category.id));
  });

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(150)]],
    parentId: this.fb.control<number | null>(null),
    imageUrl: [''],
    sortOrder: this.fb.control<number | null>(0, Validators.min(0)),
    isActive: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.categoryTree().subscribe({
      next: (tree) => {
        this.tree.set(tree);
        // giữ "editing" trỏ tới bản mới
        const e = this.editing();
        if (e) this.editing.set(this.flat().find((f) => f.category.id === e.id)?.category ?? null);
      },
      error: (err) => this.notify.error(err),
    });
  }

  edit(c: Category | null): void {
    this.editing.set(c);
    this.form.reset({
      name: c?.name ?? '',
      parentId: c?.parentId ?? null,
      imageUrl: c?.imageUrl ?? '',
      sortOrder: c?.sortOrder ?? 0,
      isActive: c?.isActive ?? true,
    });
  }

  addChild(parent: Category): void {
    this.edit(null);
    this.form.patchValue({ parentId: parent.id });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const payload = { ...v, name: v.name.trim(), imageUrl: v.imageUrl || null };
    const e = this.editing();
    (e ? this.api.updateCategory(e.id, payload) : this.api.createCategory(payload)).subscribe({
      next: () => {
        this.notify.success(e ? 'Đã lưu danh mục' : 'Đã thêm danh mục');
        this.edit(null);
        this.load();
        this.catalog.reload();
      },
      error: (err) => this.notify.error(err),
    });
  }

  deactivate(c: Category): void {
    if (!confirm(`Ẩn danh mục "${c.name}"?`)) return;
    this.api.deactivateCategory(c.id).subscribe({
      next: () => {
        this.notify.success('Đã ẩn danh mục');
        this.load();
        this.catalog.reload();
      },
      error: (err) => this.notify.error(err),
    });
  }
}
