import { DatePipe } from '@angular/common';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { MatBadgeModule } from '@angular/material/badge';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { NotificationApi, ProfileApi, SessionApi } from '../../core/api/apis';
import { AppNotification, LoginSession, Profile } from '../../core/api/types';
import { AuthService } from '../../core/auth/auth.service';
import { NotifyService } from '../../core/notify.service';

@Component({
  selector: 'app-account',
  imports: [
    DatePipe,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatTableModule,
    MatListModule,
    MatBadgeModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatTooltipModule,
  ],
  templateUrl: './account.html',
  styleUrl: './account.scss',
})
export class Account implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly notify = inject(NotifyService);
  private readonly profileApi = inject(ProfileApi);
  private readonly sessionApi = inject(SessionApi);
  private readonly notificationApi = inject(NotificationApi);

  // ---- token
  private readonly now = signal(Date.now());
  /** Số giây còn lại của access token, đếm ngược theo đồng hồ */
  protected readonly secondsLeft = computed(() => {
    const exp = this.auth.claims()?.exp;
    return exp ? Math.max(0, Math.floor(exp - this.now() / 1000)) : 0;
  });
  protected readonly countdown = computed(() => {
    const s = this.secondsLeft();
    return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
  });
  protected readonly refreshing = signal(false);

  // ---- profile
  protected readonly profile = signal<Profile | null>(null);
  protected readonly profileError = signal<string | null>(null);

  // ---- sessions
  protected readonly sessions = signal<LoginSession[]>([]);
  protected readonly sessionsLoading = signal(false);
  protected readonly sessionColumns = ['device', 'ipAddress', 'lastActiveAt', 'expiresAt', 'actions'];

  // ---- notifications
  protected readonly notifications = signal<AppNotification[]>([]);
  protected readonly notificationTotal = signal(0);
  protected readonly notificationPage = signal(0);
  protected readonly notificationSize = signal(10);
  protected readonly unreadCount = signal(0);
  protected readonly notificationsLoading = signal(false);

  constructor() {
    const timer = setInterval(() => this.now.set(Date.now()), 1000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));
  }

  ngOnInit(): void {
    this.loadProfile();
    this.loadSessions();
    this.loadNotifications();
  }

  // ---------------------------------------------------------------- token

  refreshToken(): void {
    this.refreshing.set(true);
    this.auth
      .refresh()
      .pipe(finalize(() => this.refreshing.set(false)))
      .subscribe({
        next: () => {
          this.notify.success('Đã cấp access token mới (refresh token cũng được xoay vòng)');
          this.loadSessions();
        },
        error: (err) => {
          this.notify.error(err);
          this.auth.sessionExpired();
        },
      });
  }

  logout(): void {
    this.auth.logout().subscribe();
  }

  // ---------------------------------------------------------------- profile

  loadProfile(): void {
    const userId = this.auth.claims()?.userId;
    if (!userId) return;
    this.profileError.set(null);
    this.profileApi.getByUserId(userId).subscribe({
      next: (p) => this.profile.set(p),
      error: (err) => {
        this.profileError.set('Chưa lấy được hồ sơ (profile-service chạy chưa / consumer Kafka đã tạo chưa?)');
        this.notify.error(err);
      },
    });
  }

  // ---------------------------------------------------------------- sessions

  loadSessions(): void {
    this.sessionsLoading.set(true);
    this.sessionApi
      .list()
      .pipe(finalize(() => this.sessionsLoading.set(false)))
      .subscribe({
        next: (list) => this.sessions.set(list),
        error: (err) => this.notify.error(err),
      });
  }

  revokeSession(session: LoginSession): void {
    const label = `${session.browser} / ${session.os}`;
    if (!confirm(session.current ? 'Đây là phiên hiện tại, đăng xuất luôn?' : `Đăng xuất thiết bị ${label}?`)) return;
    if (session.current) {
      this.logout();
      return;
    }
    this.sessionApi.revoke(session.sessionId).subscribe({
      next: () => {
        this.notify.success(`Đã đăng xuất ${label}`);
        this.loadSessions();
      },
      error: (err) => this.notify.error(err),
    });
  }

  // ---------------------------------------------------------------- notifications

  loadNotifications(): void {
    this.notificationsLoading.set(true);
    this.notificationApi
      .list(this.notificationPage(), this.notificationSize())
      .pipe(finalize(() => this.notificationsLoading.set(false)))
      .subscribe({
        next: (page) => {
          this.notifications.set(page.content);
          this.notificationTotal.set(page.totalElements);
        },
        error: (err) => this.notify.error(err),
      });
    this.loadUnreadCount();
  }

  loadUnreadCount(): void {
    this.notificationApi.unreadCount().subscribe({
      next: (count) => this.unreadCount.set(count),
      error: () => this.unreadCount.set(0),
    });
  }

  onNotificationPage(event: PageEvent): void {
    this.notificationPage.set(event.pageIndex);
    this.notificationSize.set(event.pageSize);
    this.loadNotifications();
  }

  markAsRead(item: AppNotification): void {
    if (item.read) return;
    this.notificationApi.markAsRead(item.id).subscribe({
      next: () => {
        this.notifications.update((list) => list.map((n) => (n.id === item.id ? { ...n, read: true } : n)));
        this.unreadCount.update((c) => Math.max(0, c - 1));
      },
      error: (err) => this.notify.error(err),
    });
  }

  notificationIcon(item: AppNotification): string {
    switch (item.type) {
      case 'VERIFY_ACCOUNT':
        return 'mark_email_read';
      case 'NEW_DEVICE_LOGIN':
        return 'devices';
      case 'ORDER_CONFIRMATION':
        return 'receipt_long';
      case 'PAYMENT_CONFIRMATION':
        return 'payments';
      default:
        return 'notifications';
    }
  }
}
