import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { API_BASE } from '../api/api-client';
import { ApiError } from '../api/api-error';
import { AuthService } from './auth.service';

/** Các API auth không cần (và không được) tự refresh khi gặp 401 */
const NO_REFRESH_PATHS = ['/identity/auth/login', '/identity/auth/refresh-token', '/identity/auth/logout'].map(
  (p) => API_BASE + p,
);

const withToken = (req: HttpRequest<unknown>, token: string | null) =>
  token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

/**
 * 1. Gắn access token vào mọi request /api.
 * 2. Gặp 401 -> refresh 1 lần rồi gửi lại request; refresh thất bại -> về trang đăng nhập.
 * 3. Chuẩn hóa mọi lỗi về ApiError (message, code, traceId).
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(API_BASE)) return next(req);

  const auth = inject(AuthService);
  const skipRefresh = NO_REFRESH_PATHS.some((p) => req.url.startsWith(p));

  return next(withToken(req, auth.getAccessToken())).pipe(
    catchError((err: unknown) => {
      const canRefresh = err instanceof HttpErrorResponse && err.status === 401 && !skipRefresh;
      if (!canRefresh) return throwError(() => ApiError.from(err));

      return auth.refresh().pipe(
        catchError((refreshErr) => {
          auth.sessionExpired();
          return throwError(() => ApiError.from(refreshErr));
        }),
        switchMap((newToken) =>
          next(withToken(req, newToken)).pipe(catchError((retryErr) => throwError(() => ApiError.from(retryErr)))),
        ),
      );
    }),
  );
};
