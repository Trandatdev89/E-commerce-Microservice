/** Các claim identity-service ghi vào access token */
export interface AccessTokenClaims {
  sub: string;
  userId: string;
  /** Các role cách nhau bởi dấu cách, vd "CLIENT SELLER" */
  scope: string;
  /** id phiên đăng nhập (idt_refresh_token) */
  sid?: number;
  iss: string;
  jti: string;
  iat: number;
  exp: number;
}

/**
 * Đọc payload của JWT để hiển thị (username, role, hạn dùng).
 * Chỉ giải mã, KHÔNG kiểm tra chữ ký - việc xác thực luôn do backend làm.
 */
export function decodeJwt(token: string | null): AccessTokenClaims | null {
  if (!token) return null;
  try {
    const payload = token.split('.')[1];
    if (!payload) return null;
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const bytes = Uint8Array.from(atob(base64), (c) => c.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes)) as AccessTokenClaims;
  } catch {
    return null;
  }
}
