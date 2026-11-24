import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ResponseData } from './types';

/** Mọi API đi qua gateway: /api/v1/... (dev server proxy /api -> http://localhost:8222) */
export const API_BASE = '/api/v1';

export type Params = Record<string, string | number | boolean | readonly (string | number)[]>;

/** Bọc HttpClient: thêm prefix /api/v1 và trả thẳng phần data trong ResponseData */
@Injectable({ providedIn: 'root' })
export class ApiClient {
  private readonly http = inject(HttpClient);

  get<T>(url: string, params?: Params): Observable<T> {
    return this.http
      .get<ResponseData<T>>(API_BASE + url, { params: new HttpParams({ fromObject: params ?? {} }) })
      .pipe(map((res) => res.data));
  }

  post<T>(url: string, body: unknown = {}): Observable<T> {
    return this.http.post<ResponseData<T>>(API_BASE + url, body).pipe(map((res) => res.data));
  }

  put<T>(url: string, body: unknown = {}): Observable<T> {
    return this.http.put<ResponseData<T>>(API_BASE + url, body).pipe(map((res) => res.data));
  }

  patch<T>(url: string, body: unknown = {}): Observable<T> {
    return this.http.patch<ResponseData<T>>(API_BASE + url, body).pipe(map((res) => res.data));
  }

  delete<T>(url: string): Observable<T> {
    return this.http.delete<ResponseData<T>>(API_BASE + url).pipe(map((res) => res.data));
  }
}
