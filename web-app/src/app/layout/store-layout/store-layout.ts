import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatBadgeModule } from '@angular/material/badge';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { CartService } from '../../core/cart/cart.service';
import { CatalogStore } from '../../core/catalog.store';
import { BRAND_NAME } from '../../shared/format';

/** Khung trang cho khách: topbar đen + header + thanh danh mục + footer (theo Figma) */
@Component({
  selector: 'app-store-layout',
  imports: [RouterOutlet, RouterLink, FormsModule, MatIconModule, MatButtonModule, MatMenuModule, MatBadgeModule, MatDividerModule],
  templateUrl: './store-layout.html',
  styleUrl: './store-layout.scss',
})
export class StoreLayout implements OnInit {
  protected readonly auth = inject(AuthService);
  protected readonly cart = inject(CartService);
  protected readonly catalog = inject(CatalogStore);
  private readonly router = inject(Router);

  protected readonly brandName = BRAND_NAME;
  protected readonly keyword = signal('');
  protected readonly year = new Date().getFullYear();

  ngOnInit(): void {
    this.catalog.load();
    // Đồng bộ ô tìm kiếm với ?keyword= khi điều hướng
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => {
      const kw = this.router.parseUrl(this.router.url).queryParamMap.get('keyword');
      this.keyword.set(kw ?? '');
      window.scrollTo({ top: 0 });
    });
  }

  search(): void {
    const keyword = this.keyword().trim();
    this.router.navigate(['/products'], { queryParams: keyword ? { keyword } : {} });
  }

  logout(): void {
    this.auth.logout().subscribe();
  }
}
