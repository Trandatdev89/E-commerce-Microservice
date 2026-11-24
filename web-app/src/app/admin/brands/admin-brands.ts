import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { ProductAdminApi } from '../../core/api/product-api';
import { Brand } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';
import { PLACEHOLDER_IMAGE } from '../../shared/format';

@Component({
  selector: 'app-admin-brands',
  imports: [
    ReactiveFormsModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatSlideToggleModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
  ],
  template: `
    <div class="admin-page">
      <div class="admin-head">
        <div>
          <h1>Thương hiệu</h1>
          <p class="muted">Slug được backend tự sinh từ tên.</p>
        </div>
        <button mat-flat-button (click)="edit(null)"><mat-icon>add</mat-icon> Thêm thương hiệu</button>
      </div>

      <div class="split">
        <section class="panel">
          <table mat-table [dataSource]="brands()" class="admin-table">
            <ng-container matColumnDef="name">
              <th mat-header-cell *matHeaderCellDef>Thương hiệu</th>
              <td mat-cell *matCellDef="let b">
                <span class="name-cell">
                  <img class="thumb" [src]="b.logoUrl || placeholder" alt="" />
                  <span>
                    <strong>{{ b.name }}</strong>
                    <small class="muted">/{{ b.slug }}</small>
                  </span>
                </span>
              </td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Trạng thái</th>
              <td mat-cell *matCellDef="let b">
                <span [class]="b.isActive ? 'badge badge-green' : 'badge badge-gray'">{{ b.isActive ? 'Đang dùng' : 'Đã ẩn' }}</span>
              </td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef></th>
              <td mat-cell *matCellDef="let b" class="actions">
                <button mat-icon-button (click)="edit(b)" matTooltip="Sửa"><mat-icon>edit</mat-icon></button>
                @if (b.isActive) {
                  <button mat-icon-button (click)="deactivate(b)" matTooltip="Ẩn"><mat-icon>visibility_off</mat-icon></button>
                }
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="columns"></tr>
            <tr mat-row *matRowDef="let row; columns: columns" [class.inactive]="!row.isActive"></tr>
          </table>
        </section>

        <section class="panel">
          <h2><mat-icon>{{ editing() ? 'edit' : 'add' }}</mat-icon> {{ editing() ? 'Sửa: ' + editing()!.name : 'Thêm thương hiệu' }}</h2>
          <form [formGroup]="form" (ngSubmit)="save()">
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Tên thương hiệu</mat-label>
              <input matInput formControlName="name" />
              <mat-error>Bắt buộc, tối đa 150 ký tự</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>URL logo</mat-label>
              <input matInput formControlName="logoUrl" placeholder="https://..." />
              <mat-hint>TODO file-service</mat-hint>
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
})
export class AdminBrands implements OnInit {
  private readonly api = inject(ProductAdminApi);
  private readonly notify = inject(NotifyService);
  private readonly catalog = inject(CatalogStore);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly columns = ['name', 'status', 'actions'];
  protected readonly placeholder = PLACEHOLDER_IMAGE;
  protected readonly brands = signal<Brand[]>([]);
  protected readonly editing = signal<Brand | null>(null);

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(150)]],
    logoUrl: [''],
    isActive: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.brands().subscribe({
      next: (b) => this.brands.set(b),
      error: (err) => this.notify.error(err),
    });
  }

  edit(b: Brand | null): void {
    this.editing.set(b);
    this.form.reset({ name: b?.name ?? '', logoUrl: b?.logoUrl ?? '', isActive: b?.isActive ?? true });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const payload = { name: v.name.trim(), logoUrl: v.logoUrl || null, isActive: v.isActive };
    const e = this.editing();
    (e ? this.api.updateBrand(e.id, payload) : this.api.createBrand(payload)).subscribe({
      next: () => {
        this.notify.success(e ? 'Đã lưu thương hiệu' : 'Đã thêm thương hiệu');
        this.edit(null);
        this.load();
        this.catalog.reload();
      },
      error: (err) => this.notify.error(err),
    });
  }

  deactivate(b: Brand): void {
    if (!confirm(`Ẩn thương hiệu "${b.name}"?`)) return;
    this.api.deactivateBrand(b.id).subscribe({
      next: () => {
        this.notify.success('Đã ẩn thương hiệu');
        this.load();
        this.catalog.reload();
      },
      error: (err) => this.notify.error(err),
    });
  }
}
