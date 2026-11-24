import { HttpErrorResponse } from '@angular/common/http';
import { ResponseData, SubError } from './types';

/** Lỗi đã chuẩn hóa từ ResponseData, kèm traceId để tra log / Zipkin */
export class ApiError extends Error {
  constructor(
    message: string,
    readonly status: number,
    readonly code: string | null,
    readonly traceId: string | null,
    readonly fieldErrors: SubError[] = [],
  ) {
    super(message);
  }

  static from(error: unknown): ApiError {
    if (error instanceof ApiError) return error;
    if (!(error instanceof HttpErrorResponse)) {
      return new ApiError(error instanceof Error ? error.message : String(error), 0, null, null);
    }
    if (error.status === 0) {
      return new ApiError('Không kết nối được server (gateway 8222 đã chạy chưa?)', 0, null, null);
    }
    const body = error.error as Partial<ResponseData<unknown>> | null;
    const isResponseData = !!body && typeof body === 'object' && ('soaErrorCode' in body || 'status' in body);
    // Lỗi không phải từ service (proxy / gateway chưa chạy, service chưa đăng ký Eureka...)
    if (!isResponseData && error.status >= 500) {
      return new ApiError(
        error.status === 503
          ? 'Service chưa sẵn sàng (đã đăng ký Eureka chưa?)'
          : 'Không kết nối được server (gateway 8222 đã chạy chưa?)',
        error.status,
        null,
        error.headers.get('X-Trace-Id'),
      );
    }
    const fieldErrors = Array.isArray(body?.data) ? (body.data as SubError[]) : [];
    const message =
      fieldErrors.length > 0
        ? fieldErrors.map((e) => e.message).join('; ')
        : body?.soaErrorDesc || body?.error || error.message;
    return new ApiError(
      message,
      error.status,
      body?.soaErrorCode ?? null,
      body?.transactionId ?? error.headers.get('X-Trace-Id'),
      fieldErrors,
    );
  }
}
