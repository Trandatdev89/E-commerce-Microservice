import { Routes } from '@angular/router';
import { roleGuard } from '../core/auth/guards';
import { AdminLayout } from './admin-layout';

export const adminRoutes: Routes = [
  {
    path: '',
    component: AdminLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'products' },
      {
        path: 'products',
        title: 'Quản lý sản phẩm',
        loadComponent: () => import('./products/admin-products').then((m) => m.AdminProducts),
      },
      {
        path: 'products/:id',
        title: 'Sản phẩm',
        loadComponent: () => import('./product-edit/admin-product-edit').then((m) => m.AdminProductEdit),
      },
      {
        path: 'categories',
        title: 'Danh mục',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./categories/admin-categories').then((m) => m.AdminCategories),
      },
      {
        path: 'brands',
        title: 'Thương hiệu',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./brands/admin-brands').then((m) => m.AdminBrands),
      },
      {
        path: 'attributes',
        title: 'Thuộc tính',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./attributes/admin-attributes').then((m) => m.AdminAttributes),
      },
    ],
  },
];
