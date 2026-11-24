import { Injectable, inject } from '@angular/core';
import { ApiClient } from './api-client';
import { AppNotification, LoginSession, Page, Profile } from './types';

/** /identity/sessions - các thiết bị đang đăng nhập */
@Injectable({ providedIn: 'root' })
export class SessionApi {
  private readonly api = inject(ApiClient);

  list() {
    return this.api.get<LoginSession[]>('/identity/sessions');
  }

  revoke(sessionId: number) {
    return this.api.delete<void>(`/identity/sessions/${sessionId}`);
  }
}

@Injectable({ providedIn: 'root' })
export class ProfileApi {
  private readonly api = inject(ApiClient);

  getByUserId(userId: string) {
    return this.api.get<Profile>(`/profile/external/private/${userId}`);
  }
}

/** /notification/me - thông báo của người đang đăng nhập */
@Injectable({ providedIn: 'root' })
export class NotificationApi {
  private readonly api = inject(ApiClient);

  list(page = 0, size = 10) {
    return this.api.get<Page<AppNotification>>('/notification/me', { page, size });
  }

  unreadCount() {
    return this.api.get<number>('/notification/me/unread-count');
  }

  markAsRead(id: string) {
    return this.api.put<void>(`/notification/me/${id}/read`);
  }
}
