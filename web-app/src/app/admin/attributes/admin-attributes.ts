import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ProductAdminApi } from '../../core/api/product-api';
import { Attribute, AttributeValue } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';

@Component({
  selector: 'app-admin-attributes',
  imports: [
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSlideToggleModule,
    MatChipsModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
  ],
  template: `
    <div class="admin-page">
      <div class="admin-head">
        <div>
          <h1>Thuộc tính biến thể</h1>
          <p class="muted">Dùng để tạo SKU, vd Màu sắc (Đen, Trắng), Dung lượng (128GB, 256GB). Bấm vào giá trị để sửa.</p>
        </div>
        <button mat-flat-button (click)="edit(null)"><mat-icon>add</mat-icon> Thêm thuộc tính</button>
      </div>

      <div class="split">
        <div>
          @for (a of attributes(); track a.id) {
            <section class="panel" [class.inactive]="!a.isActive">
              <h2>
                <mat-icon>tune</mat-icon> {{ a.name }} <code class="muted">{{ a.code }}</code>
                <span class="spacer"></span>
                <button mat-icon-button (click)="edit(a)" matTooltip="Sửa thuộc tính"><mat-icon>edit</mat-icon></button>
              </h2>
              <mat-chip-set>
                @for (v of a.values; track v.id) {
                  <mat-chip [class.inactive]="!v.isActive" (click)="editValue(v)" [highlighted]="editingValue()?.id === v.id">
                    {{ v.value }}
                    @if (v.isActive) {
                      <button matChipRemove (click)="deactivateValue(v); $event.stopPropagation()" aria-label="Ẩn giá trị">
                        <mat-icon>cancel</mat-icon>
                      </button>
                    }
                  </mat-chip>
                }
              </mat-chip-set>
              <div class="add-value">
                <mat-form-field appearance="outline" subscriptSizing="dynamic">
                  <mat-label>{{ editingValue()?.attributeId === a.id ? 'Sửa giá trị' : 'Giá trị mới' }}</mat-label>
                  <input matInput [(ngModel)]="valueDraft[a.id]" (keyup.enter)="saveValue(a)" maxlength="100" />
                </mat-form-field>
                <button mat-stroked-button (click)="saveValue(a)">
                  <mat-icon>{{ editingValue()?.attributeId === a.id ? 'save' : 'add' }}</mat-icon>
                  {{ editingValue()?.attributeId === a.id ? 'Lưu' : 'Thêm' }}
                </button>
                @if (editingValue()?.attributeId === a.id) {
                  <button mat-button (click)="cancelValue(a)">Hủy</button>
                }
              </div>
            </section>
          } @empty {
            <section class="panel muted">Chưa có thuộc tính</section>
          }
        </div>

        <section class="panel">
          <h2><mat-icon>{{ editing() ? 'edit' : 'add' }}</mat-icon> {{ editing() ? 'Sửa: ' + editing()!.name : 'Thêm thuộc tính' }}</h2>
          <form [formGroup]="form" (ngSubmit)="save()">
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Mã (viết HOA)</mat-label>
              <input matInput formControlName="code" placeholder="COLOR, SIZE, STORAGE" />
              <mat-error>Viết HOA, không dấu, vd COLOR</mat-error>
              @if (editing()) {
                <mat-hint>Không đổi được mã sau khi tạo</mat-hint>
              }
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Tên hiển thị</mat-label>
              <input matInput formControlName="name" placeholder="Màu sắc" />
              <mat-error>Bắt buộc</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Thứ tự hiển thị</mat-label>
              <input matInput type="number" min="0" formControlName="sortOrder" />
            </mat-form-field>
            <mat-slide-toggle formControlName="isActive">Đang dùng</mat-slide-toggle>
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
    h2 code {
      font-size: 12px;
    }
    .spacer {
      flex: 1;
    }
    .add-value {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-top: 12px;
    }
    .add-value mat-form-field {
      flex: 1;
    }
  `,
})
export class AdminAttributes implements OnInit {
  private readonly api = inject(ProductAdminApi);
  private readonly notify = inject(NotifyService);
  private readonly catalog = inject(CatalogStore);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly attributes = signal<Attribute[]>([]);
  protected readonly editing = signal<Attribute | null>(null);
  protected readonly editingValue = signal<AttributeValue | null>(null);
  /** Ô nhập giá trị theo từng thuộc tính */
  protected valueDraft: Record<number, string> = {};

  protected readonly form = this.fb.group({
    code: ['', [Validators.required, Validators.pattern(/^[A-Z][A-Z0-9_]{1,49}$/)]],
    name: ['', Validators.required],
    sortOrder: this.fb.control<number | null>(0, Validators.min(0)),
    isActive: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.attributes().subscribe({
      next: (a) => this.attributes.set(a),
      error: (err) => this.notify.error(err),
    });
  }

  private changed(message: string): void {
    this.notify.success(message);
    this.load();
    this.catalog.reload();
  }

  edit(a: Attribute | null): void {
    this.editing.set(a);
    this.form.reset({ code: a?.code ?? '', name: a?.name ?? '', sortOrder: a?.sortOrder ?? 0, isActive: a?.isActive ?? true });
    if (a) this.form.controls.code.disable();
    else this.form.controls.code.enable();
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const payload = { ...v, code: v.code.trim().toUpperCase(), name: v.name.trim() };
    const e = this.editing();
    (e ? this.api.updateAttribute(e.id, payload) : this.api.createAttribute(payload)).subscribe({
      next: () => {
        this.edit(null);
        this.changed(e ? 'Đã lưu thuộc tính' : 'Đã thêm thuộc tính');
      },
      error: (err) => this.notify.error(err),
    });
  }

  editValue(v: AttributeValue): void {
    this.editingValue.set(v);
    this.valueDraft[v.attributeId] = v.value;
  }

  cancelValue(a: Attribute): void {
    this.editingValue.set(null);
    this.valueDraft[a.id] = '';
  }

  saveValue(a: Attribute): void {
    const value = (this.valueDraft[a.id] ?? '').trim();
    if (!value) return;
    const ev = this.editingValue();
    const call$ =
      ev && ev.attributeId === a.id
        ? this.api.updateValue(ev.id, { value, sortOrder: ev.sortOrder, isActive: true })
        : this.api.addValue(a.id, { value, sortOrder: a.values.length + 1 });
    call$.subscribe({
      next: () => {
        this.cancelValue(a);
        this.changed(ev ? 'Đã lưu giá trị' : `Đã thêm "${value}"`);
      },
      error: (err) => this.notify.error(err),
    });
  }

  deactivateValue(v: AttributeValue): void {
    this.api.deactivateValue(v.id).subscribe({
      next: () => this.changed(`Đã ẩn "${v.value}"`),
      error: (err) => this.notify.error(err),
    });
  }
}
