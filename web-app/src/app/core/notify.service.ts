import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ApiError } from './api/api-error';

/** Thông báo dạng snackbar. Lỗi API hiển thị kèm mã lỗi + traceId để tra log / Zipkin */
@Injectable({ providedIn: 'root' })
export class NotifyService {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.snackBar.open(message, 'Đóng', { duration: 3000, panelClass: 'snack-success' });
  }

  error(error: unknown): void {
    const e = ApiError.from(error);
    const extra = [e.code, e.traceId && `trace: ${e.traceId}`].filter(Boolean).join(' · ');
    this.snackBar.open(extra ? `${e.message} (${extra})` : e.message, 'Đóng', {
      duration: 8000,
      panelClass: 'snack-error',
    });
    console.error('[API]', e);
  }
}
