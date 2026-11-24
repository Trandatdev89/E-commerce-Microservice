import { Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth/auth.service';
import { BRAND_NAME } from '../shared/format';

/** Khung trang quản trị: sidenav trái + nội dung (Figma "Admin UI") */
@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatSidenavModule, MatListModule, MatIconModule, MatButtonModule, MatTooltipModule],
  template: `
    <mat-sidenav-container class="shell">
      <mat-sidenav mode="side" opened class="side">
        <a routerLink="/admin" class="logo">
          <span class="logo-mark"><mat-icon>shopping_bag</mat-icon></span>
          <span>
            <strong>{{ brand }}</strong>
            <small>Seller Center</small>
          </span>
        </a>
        <mat-nav-list>
          @for (item of menu(); track item.link) {
            <a mat-list-item [routerLink]="item.link" routerLinkActive="active">
              <mat-icon matListItemIcon>{{ item.icon }}</mat-icon>
              <span matListItemTitle>{{ item.label }}</span>
            </a>
          }
        </mat-nav-list>
        <div class="side-foot">
          <a mat-list-item routerLink="/" class="back"><mat-icon>storefront</mat-icon> Về cửa hàng</a>
        </div>
      </mat-sidenav>

      <mat-sidenav-content class="main">
        <header class="topbar">
          <span class="muted">Quản trị sản phẩm · product-service</span>
          <span class="spacer"></span>
          <span class="user">
            <mat-icon>account_circle</mat-icon>
            <strong>{{ auth.claims()?.sub }}</strong>
            @for (r of auth.roles(); track r) {
              <span class="badge badge-blue">{{ r }}</span>
            }
          </span>
          <button mat-icon-button (click)="logout()" matTooltip="Đăng xuất"><mat-icon>logout</mat-icon></button>
        </header>
        <router-outlet />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: `
    .shell {
      height: 100vh;
      background: var(--page-bg);
    }
    .side {
      width: 248px;
      border-right: 1px solid var(--border);
      background: var(--brand-dark);
      color: #ddd;
      --mat-list-list-item-label-text-color: #ddd;
      --mat-list-list-item-leading-icon-color: #9a9a9a;
      --mat-list-list-item-hover-label-text-color: #fff;
    }
    .logo {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 20px 16px;
      color: #fff;
      text-decoration: none;
    }
    .logo strong,
    .logo small {
      display: block;
    }
    .logo strong {
      text-transform: uppercase;
      font-weight: 800;
    }
    .logo small {
      color: var(--brand-yellow);
      font-size: 11px;
    }
    .logo-mark {
      display: grid;
      place-items: center;
      width: 38px;
      height: 38px;
      border-radius: 10px;
      background: linear-gradient(135deg, var(--brand-orange), var(--brand-yellow));
    }
    a.active {
      --mat-list-list-item-label-text-color: #fff;
      --mat-list-list-item-leading-icon-color: var(--brand-yellow);
      background: rgb(255 255 255 / 8%);
      border-radius: 8px;
    }
    mat-nav-list {
      padding: 0 8px;
    }
    .side-foot {
      position: absolute;
      bottom: 12px;
      left: 8px;
      right: 8px;
    }
    .back {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 10px 16px;
      color: #bbb;
      text-decoration: none;
    }
    .topbar {
      position: sticky;
      top: 0;
      z-index: 5;
      display: flex;
      align-items: center;
      gap: 12px;
      height: 60px;
      padding: 0 24px;
      background: var(--surface);
      border-bottom: 1px solid var(--border);
    }
    .spacer {
      flex: 1;
    }
    .user {
      display: flex;
      align-items: center;
      gap: 6px;
    }
    .user mat-icon {
      color: var(--brand-blue);
    }
  `,
})
export class AdminLayout {
  protected readonly auth = inject(AuthService);
  protected readonly brand = BRAND_NAME;

  /** Danh mục / thương hiệu / thuộc tính chỉ ADMIN quản lý (backend cũng chặn bằng @PreAuthorize) */
  protected readonly menu = computed(() => {
    const items = [{ link: '/admin/products', icon: 'inventory_2', label: 'Sản phẩm' }];
    if (this.auth.hasAnyRole('ADMIN')) {
      items.push(
        { link: '/admin/categories', icon: 'account_tree', label: 'Danh mục' },
        { link: '/admin/brands', icon: 'verified', label: 'Thương hiệu' },
        { link: '/admin/attributes', icon: 'tune', label: 'Thuộc tính' },
      );
    }
    return items;
  });

  logout(): void {
    this.auth.logout().subscribe();
  }
}
