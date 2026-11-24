import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ProductAdminApi } from '../../core/api/product-api';
import { ProductQuery, ProductStatus, ProductSummary } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';
import { PLACEHOLDER_IMAGE, PriceRangePipe } from '../../shared/format';

export const STATUS_LABEL: Record<ProductStatus | string, { label: string; css: string }> = {
  DRAFT: { label: 'Nháp', css: 'badge badge-gray' },
  ACTIVE: { label: 'Đang bán', css: 'badge badge-green' },
  HIDDEN: { label: 'Đã ẩn', css: 'badge badge-red' },
};

@Component({
  selector: 'app-admin-products',
  imports: [
    DatePipe,
    FormsModule,
    RouterLink,
    MatTableModule,
    MatPaginatorModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    PriceRangePipe,
  ],
  template: `
    <div class="admin-page">
      <div class="admin-head">
        <div>
          <h1>Sản phẩm</h1>
          <p class="muted">Sản phẩm mới ở trạng thái Nháp. Thêm SKU + ảnh rồi chuyển Đang bán để hiện cho khách.</p>
        </div>
        <a mat-flat-button routerLink="/admin/products/new"><mat-icon>add</mat-icon> Thêm sản phẩm</a>
      </div>

      <div class="panel">
        <div class="toolbar">
          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="grow">
            <mat-label>Tìm theo tên</mat-label>
            <mat-icon matPrefix>search</mat-icon>
            <input matInput [(ngModel)]="keyword" (keyup.enter)="search()" />
          </mat-form-field>
          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label>Trạng thái</mat-label>
            <mat-select [(ngModel)]="status" (selectionChange)="search()">
              <mat-option [value]="null">Tất cả</mat-option>
              <mat-option value="DRAFT">Nháp</mat-option>
              <mat-option value="ACTIVE">Đang bán</mat-option>
              <mat-option value="HIDDEN">Đã ẩn</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label>Danh mục</mat-label>
            <mat-select [(ngModel)]="categoryId" (selectionChange)="search()">
              <mat-option [value]="null">Tất cả</mat-option>
              @for (f of catalog.flatCategories(); track f.category.id) {
                <mat-option [value]="f.category.id">{{ f.label }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <button mat-stroked-button (click)="search()"><mat-icon>search</mat-icon> Lọc</button>
        </div>

        @if (loading()) {
          <mat-progress-bar mode="indeterminate" />
        }
        <table mat-table [dataSource]="rows()" class="admin-table">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef>Sản phẩm</th>
            <td mat-cell *matCellDef="let p">
              <span class="name-cell">
                <img class="thumb" [src]="p.imageUrl || placeholder" alt="" />
                <span>
                  <strong>{{ p.name }}</strong>
                  <small class="muted">#{{ p.id }} · {{ p.slug }}</small>
                </span>
              </span>
            </td>
          </ng-container>
          <ng-container matColumnDef="category">
            <th mat-header-cell *matHeaderCellDef>Danh mục</th>
            <td mat-cell *matCellDef="let p">{{ p.categoryName }}</td>
          </ng-container>
          <ng-container matColumnDef="brand">
            <th mat-header-cell *matHeaderCellDef>Thương hiệu</th>
            <td mat-cell *matCellDef="let p">{{ p.brandName || '—' }}</td>
          </ng-container>
          <ng-container matColumnDef="price">
            <th mat-header-cell *matHeaderCellDef>Giá</th>
            <td mat-cell *matCellDef="let p">{{ p.minPrice | priceRange: p.maxPrice }}</td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Trạng thái</th>
            <td mat-cell *matCellDef="let p">
              <span [class]="statusLabel[p.status].css">{{ statusLabel[p.status].label }}</span>
            </td>
          </ng-container>
          <ng-container matColumnDef="createdAt">
            <th mat-header-cell *matHeaderCellDef>Ngày tạo</th>
            <td mat-cell *matCellDef="let p">{{ p.createdAt | date: 'dd/MM/yyyy' }}</td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columns"></tr>
          <tr mat-row *matRowDef="let row; columns: columns" class="clickable" (click)="open(row)"></tr>
          <tr class="mat-row" *matNoDataRow>
            <td class="mat-cell muted" [attr.colspan]="columns.length" style="padding: 24px; text-align: center">
              {{ loading() ? 'Đang tải...' : 'Chưa có sản phẩm nào' }}
            </td>
          </tr>
        </table>
        <mat-paginator
          [length]="total()"
          [pageIndex]="page()"
          [pageSize]="size()"
          [pageSizeOptions]="[10, 20, 50]"
          (page)="onPage($event)"
        />
      </div>
    </div>
  `,
  styleUrl: '../admin-common.scss',
})
export class AdminProducts implements OnInit {
  private readonly api = inject(ProductAdminApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);
  protected readonly catalog = inject(CatalogStore);

  protected readonly columns = ['name', 'category', 'brand', 'price', 'status', 'createdAt'];
  protected readonly statusLabel = STATUS_LABEL;
  protected readonly placeholder = PLACEHOLDER_IMAGE;

  protected keyword = '';
  protected status: ProductStatus | null = null;
  protected categoryId: number | null = null;

  protected readonly rows = signal<ProductSummary[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(false);

  ngOnInit(): void {
    this.catalog.load();
    this.load();
  }

  search(): void {
    this.page.set(0);
    this.load();
  }

  load(): void {
    const query: ProductQuery = {
      keyword: this.keyword.trim() || undefined,
      status: this.status ?? undefined,
      categoryId: this.categoryId ?? undefined,
      page: this.page(),
      size: this.size(),
    };
    this.loading.set(true);
    this.api
      .search(query)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (res) => {
          this.rows.set(res.content);
          this.total.set(res.totalElements);
        },
        error: (err) => this.notify.error(err),
      });
  }

  onPage(e: PageEvent): void {
    this.page.set(e.pageIndex);
    this.size.set(e.pageSize);
    this.load();
  }

  open(p: ProductSummary): void {
    this.router.navigate(['/admin/products', p.id]);
  }
}
