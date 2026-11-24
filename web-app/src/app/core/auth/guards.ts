import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * Trang cần đăng nhập. Chỉ kiểm tra có token (kể cả đã hết hạn): access token hết hạn
 * thì interceptor sẽ tự refresh ở request đầu tiên, refresh hỏng mới đá về /login.
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() ? true : inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

/** Trang chỉ dành cho khách chưa đăng nhập (login, register) */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() ? inject(Router).createUrlTree(['/']) : true;
};

/** Trang cần đăng nhập và có ít nhất 1 trong các role, vd roleGuard('ADMIN', 'SELLER') */
export const roleGuard =
  (...roles: string[]): CanActivateFn =>
  (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.isLoggedIn()) return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    return auth.hasAnyRole(...roles) ? true : router.createUrlTree(['/']);
  };
