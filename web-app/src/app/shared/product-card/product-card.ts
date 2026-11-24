import { Component, computed, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ProductSummary } from '../../core/api/product-types';
import { PLACEHOLDER_IMAGE, PriceRangePipe } from '../format';

/** Card sản phẩm theo Figma: badge vàng góc trái, ảnh vuông, tên 2 dòng, giá, thanh nút đen */
@Component({
  selector: 'app-product-card',
  imports: [RouterLink, MatIconModule, PriceRangePipe],
  template: `
    <a class="card-link" [routerLink]="['/p', product().slug]">
      <div class="thumb">
        @if (badge()) {
          <span class="badge badge-yellow corner">{{ badge() }}</span>
        }
        <img [src]="product().imageUrl || placeholder" [alt]="product().name" loading="lazy" (error)="onImgError($event)" />
      </div>
      <div class="body">
        <span class="meta">{{ product().brandName || product().categoryName }}</span>
        <h3 class="name">{{ product().name }}</h3>
        <div class="price">{{ product().minPrice | priceRange: product().maxPrice }}</div>
      </div>
      <span class="cta"><mat-icon>add_shopping_cart</mat-icon> Chọn mua</span>
    </a>
  `,
  styles: `
    :host {
      display: block;
    }
    .card-link {
      display: flex;
      flex-direction: column;
      height: 100%;
      overflow: hidden;
      border: 1px solid var(--border);
      border-radius: var(--radius);
      background: var(--surface);
      text-decoration: none;
      transition:
        box-shadow 0.2s,
        transform 0.2s;
    }
    .card-link:hover {
      box-shadow: var(--shadow);
      transform: translateY(-2px);
    }
    .thumb {
      position: relative;
      aspect-ratio: 1;
      padding: 16px;
      background: #f7f8fa;
    }
    .thumb img {
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
    .corner {
      position: absolute;
      top: 10px;
      left: 10px;
      z-index: 1;
    }
    .body {
      flex: 1;
      padding: 12px 14px 10px;
    }
    .meta {
      font-size: 11px;
      color: var(--text-muted);
      text-transform: uppercase;
      letter-spacing: 0.3px;
    }
    .name {
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      min-height: 40px;
      margin: 4px 0 8px;
      font-size: 14px;
      font-weight: 600;
      line-height: 20px;
    }
    .price {
      color: var(--brand-blue);
      font-size: 15px;
    }
    .cta {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 6px;
      height: 38px;
      background: var(--brand-dark);
      color: #fff;
      font-size: 12px;
      font-weight: 600;
      text-transform: uppercase;
    }
    .cta mat-icon {
      font-size: 18px;
      width: 18px;
      height: 18px;
    }
  `,
})
export class ProductCard {
  readonly product = input.required<ProductSummary>();
  /** Nhãn góc trái, mặc định "MỚI" nếu sản phẩm tạo trong 14 ngày gần đây */
  readonly label = input<string | null>(null);

  protected readonly placeholder = PLACEHOLDER_IMAGE;
  protected readonly badge = computed(() => {
    if (this.label()) return this.label();
    const created = new Date(this.product().createdAt).getTime();
    return Date.now() - created < 14 * 24 * 3600 * 1000 ? 'MỚI' : null;
  });

  onImgError(event: Event): void {
    (event.target as HTMLImageElement).src = PLACEHOLDER_IMAGE;
  }
}
