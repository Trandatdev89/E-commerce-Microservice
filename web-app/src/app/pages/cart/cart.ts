import { Component, OnInit, inject, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { ProductPublicApi } from '../../core/api/product-api';
import { ProductSummary } from '../../core/api/product-types';
import { AuthService } from '../../core/auth/auth.service';
import { CartService, MAX_QTY_PER_ITEM } from '../../core/cart/cart.service';
import { NotifyService } from '../../core/notify.service';
import { ProductGrid } from '../../shared/product-grid';
import { PLACEHOLDER_IMAGE, VndPipe } from '../../shared/format';

export const FREE_SHIPPING_THRESHOLD = 500_000;
export const SHIPPING_FEE = 30_000;

@Component({
  selector: 'app-cart',
  imports: [RouterLink, MatIconModule, VndPipe, ProductGrid],
  templateUrl: './cart.html',
  styleUrl: './cart.scss',
})
export class Cart implements OnInit {
  protected readonly cart = inject(CartService);
  private readonly api = inject(ProductPublicApi);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotifyService);

  protected readonly placeholder = PLACEHOLDER_IMAGE;
  protected readonly maxQty = MAX_QTY_PER_ITEM;
  protected readonly freeShip = FREE_SHIPPING_THRESHOLD;
  protected readonly shippingFee = SHIPPING_FEE;
  protected readonly suggestions = signal<ProductSummary[]>([]);
  protected readonly syncing = signal(false);

  ngOnInit(): void {
    this.syncPrices();
    this.api.search({ sort: 'NEWEST', size: 4 }).subscribe({
      next: (page) => this.suggestions.set(page.content),
      error: () => this.suggestions.set([]),
    });
  }

  /** Lấy giá mới nhất của các SKU trong giỏ (giá có thể đã đổi từ lúc bỏ vào giỏ) */
  syncPrices(): void {
    const ids = this.cart.items().map((i) => i.skuId);
    if (!ids.length) return;
    this.syncing.set(true);
    this.api.skus(ids).subscribe({
      next: (skus) => {
        const { changed, removed } = this.cart.syncWith(skus);
        if (removed) this.notify.error(`${removed} sản phẩm đã ngừng bán và được bỏ khỏi giỏ`);
        else if (changed) this.notify.success(`Đã cập nhật giá mới cho ${changed} sản phẩm`);
        this.syncing.set(false);
      },
      error: () => this.syncing.set(false),
    });
  }

  shipping(): number {
    return this.cart.subtotal() >= FREE_SHIPPING_THRESHOLD || this.cart.count() === 0 ? 0 : SHIPPING_FEE;
  }

  onQtyInput(skuId: number, event: Event): void {
    this.cart.setQuantity(skuId, +(event.target as HTMLInputElement).value);
  }

  remove(skuId: number, name: string): void {
    this.cart.remove(skuId);
    this.notify.success(`Đã xóa "${name}" khỏi giỏ`);
  }

  checkout(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login'], { queryParams: { returnUrl: '/checkout' } });
      return;
    }
    this.router.navigate(['/checkout']);
  }

  onImgError(event: Event): void {
    (event.target as HTMLImageElement).src = PLACEHOLDER_IMAGE;
  }
}
