import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth/guards';
import { StoreLayout } from './layout/store-layout/store-layout';

export const routes: Routes = [
  // ---------------------------------------------------------------- trang cho khách
  {
    path: '',
    component: StoreLayout,
    children: [
      { path: '', pathMatch: 'full', title: 'United Deals', loadComponent: () => import('./pages/home/home').then((m) => m.Home) },
      {
        path: 'products',
        title: 'Sản phẩm',
        loadComponent: () => import('./pages/products/products').then((m) => m.Products),
      },
      {
        path: 'p/:slug',
        title: 'Chi tiết sản phẩm',
        loadComponent: () => import('./pages/product-detail/product-detail').then((m) => m.ProductDetail),
      },
      { path: 'cart', title: 'Giỏ hàng', loadComponent: () => import('./pages/cart/cart').then((m) => m.Cart) },
      {
        path: 'checkout',
        title: 'Đặt hàng',
        canActivate: [authGuard],
        loadComponent: () => import('./pages/checkout/checkout').then((m) => m.Checkout),
      },
      {
        path: 'login',
        title: 'Đăng nhập',
        canActivate: [guestGuard],
        loadComponent: () => import('./pages/login/login').then((m) => m.Login),
      },
      {
        path: 'register',
        title: 'Đăng ký',
        canActivate: [guestGuard],
        loadComponent: () => import('./pages/register/register').then((m) => m.Register),
      },
      {
        // Link trong email: /verify?userId=...&token=... ; không gắn guard để mở được cả khi đang đăng nhập
        path: 'verify',
        title: 'Xác thực tài khoản',
        loadComponent: () => import('./pages/verify/verify').then((m) => m.Verify),
      },
      {
        path: 'account',
        title: 'Tài khoản',
        canActivate: [authGuard],
        loadComponent: () => import('./pages/account/account').then((m) => m.Account),
      },
    ],
  },

  // ---------------------------------------------------------------- trang quản trị (ADMIN, SELLER)
  {
    path: 'admin',
    canActivate: [roleGuard('ADMIN', 'SELLER')],
    loadChildren: () => import('./admin/admin.routes').then((m) => m.adminRoutes),
  },

  { path: '**', redirectTo: '' },
];
