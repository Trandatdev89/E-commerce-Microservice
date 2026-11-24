import { Component, input } from '@angular/core';
import { ProductSummary } from '../core/api/product-types';
import { ProductCard } from './product-card/product-card';

/** Lưới card sản phẩm + khung xương khi đang tải */
@Component({
  selector: 'app-product-grid',
  imports: [ProductCard],
  template: `
    <div class="grid" [style.--cols]="columns()">
      @if (loading()) {
        @for (i of skeletons(); track i) {
          <div class="skeleton"></div>
        }
      } @else {
        @for (p of products(); track p.id) {
          <app-product-card [product]="p" [label]="label()" />
        }
      }
    </div>
  `,
  styles: `
    .grid {
      display: grid;
      grid-template-columns: repeat(var(--cols, 5), minmax(0, 1fr));
      gap: 16px;
    }
    .skeleton {
      aspect-ratio: 0.68;
      border-radius: var(--radius);
      background: linear-gradient(90deg, #eceef1 25%, #f6f7f9 50%, #eceef1 75%);
      background-size: 200% 100%;
      animation: shimmer 1.2s infinite;
    }
    @keyframes shimmer {
      to {
        background-position: -200% 0;
      }
    }
    @media (max-width: 1100px) {
      .grid {
        grid-template-columns: repeat(3, minmax(0, 1fr));
      }
    }
    @media (max-width: 640px) {
      .grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 10px;
      }
    }
  `,
})
export class ProductGrid {
  readonly products = input<ProductSummary[]>([]);
  readonly loading = input(false);
  readonly columns = input(5);
  readonly label = input<string | null>(null);

  protected skeletons(): number[] {
    return Array.from({ length: this.columns() * 2 }, (_, i) => i);
  }
}
