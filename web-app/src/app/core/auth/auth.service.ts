import { HttpBackend, HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, shareReplay, tap, throwError } from 'rxjs';
import { API_BASE, ApiClient } from '../api/api-client';
import { ApiError } from '../api/api-error';
import { AuthTokens, RegisterPayload, RegisterResult, ResponseData } from '../api/types';
import { decodeJwt } from './jwt';
import { tokenStorage } from './token-storage';

const AUTH = '/identity/auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiClient);
  private readonly router = inject(Router);
  /** HttpClient đi thẳng xuống backend, bỏ qua interceptor -> gọi refresh không bị đệ quy */
  private readonly rawHttp = new HttpClient(inject(HttpBackend));

  private readonly accessToken = signal<string | null>(tokenStorage.getAccessToken());
  private refreshInFlight$: Observable<string> | null = null;

  readonly claims = computed(() => decodeJwt(this.accessToken()));
  readonly isLoggedIn = computed(() => this.claims() !== null);
  readonly roles = computed(() => this.claims()?.scope?.split(' ').filter(Boolean) ?? []);

  hasAnyRole(...roles: string[]): boolean {
    const mine = this.roles();
    return roles.some((r) => mine.includes(r));
  }

  getAccessToken(): string | null {
    return this.accessToken();
  }

  register(payload: RegisterPayload) {
    return this.api.post<RegisterResult>(`${AUTH}/register`, payload);
  }

  verify(userId: string, token: string) {
    return this.api.get<void>(`${AUTH}/verify`, { userId, token });
  }

  resendOtp(email: string) {
    return this.api.post<void>(`${AUTH}/resend-otp`, { email });
  }

  login(username: string, password: string) {
    return this.api
      .post<AuthTokens>(`${AUTH}/login`, { username, password })
      .pipe(tap((tokens) => this.saveTokens(tokens)));
  }

  /**
   * Đổi refresh token lấy cặp token mới. Nhiều request cùng gặp 401 chỉ gọi refresh 1 lần:
   * refresh token bị rotation, gọi 2 lần song song thì lần sau dùng token đã thu hồi
   * -> backend coi là bị đánh cắp và thu hồi cả phiên.
   */
  refresh(): Observable<string> {
    if (!this.refreshInFlight$) {
      const refreshToken = tokenStorage.getRefreshToken();
      if (!refreshToken) {
        return throwError(() => new ApiError('Chưa đăng nhập', 401, null, null));
      }
      this.refreshInFlight$ = this.rawHttp
        .post<ResponseData<AuthTokens>>(`${API_BASE}${AUTH}/refresh-token`, { refreshToken })
        .pipe(
          map((res) => res.data),
          tap((tokens) => this.saveTokens(tokens)),
          map((tokens) => tokens.accessToken),
          catchError((err) => throwError(() => ApiError.from(err))),
          finalize(() => (this.refreshInFlight$ = null)),
          shareReplay(1),
        );
    }
    return this.refreshInFlight$;
  }

  /** Thu hồi token phía server (blacklist access token, revoke refresh token) rồi xóa local */
  logout(): Observable<void> {
    const accessToken = tokenStorage.getAccessToken();
    const refreshToken = tokenStorage.getRefreshToken();
    const call$ = accessToken
      ? this.api.post<void>(`${AUTH}/logout`, { accessToken, refreshToken }).pipe(catchError(() => of(undefined)))
      : of(undefined);
    return call$.pipe(
      tap(() => {
        this.clearSession();
        this.router.navigate(['/login']);
      }),
    );
  }

  /** Phiên hết hạn hẳn (refresh cũng thất bại): xóa token, về trang đăng nhập */
  sessionExpired(): void {
    this.clearSession();
    this.router.navigate(['/login'], { queryParams: { expired: 1, returnUrl: this.router.url } });
  }

  clearSession(): void {
    tokenStorage.clear();
    this.accessToken.set(null);
  }

  private saveTokens(tokens: AuthTokens): void {
    tokenStorage.save(tokens.accessToken, tokens.refreshToken);
    this.accessToken.set(tokens.accessToken);
  }
}
