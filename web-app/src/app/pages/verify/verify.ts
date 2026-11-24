import { Component, DestroyRef, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ApiError } from '../../core/api/api-error';
import { AuthService } from '../../core/auth/auth.service';
import { NotifyService } from '../../core/notify.service';
import { AuthShell } from '../../shared/auth-shell';

const RESEND_COOLDOWN_SECONDS = 60;

/**
 * 2 cách vào trang:
 *  - Bấm link trong email: /verify?userId=...&token=... -> tự gọi verify luôn
 *  - Sau khi đăng ký: /verify?userId=...&email=... -> nhập OTP bằng tay, có nút gửi lại mã
 */
@Component({
  selector: 'app-verify',
  imports: [
    AuthShell,
    FormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
  ],
  templateUrl: './verify.html',
  styleUrl: './verify.scss',
})
export class Verify implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly notify = inject(NotifyService);

  readonly userId = input<string>();
  readonly token = input<string>();
  readonly email = input<string>();

  protected readonly otp = signal('');
  protected readonly resendEmail = signal('');
  protected readonly loading = signal(false);
  protected readonly verified = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly cooldown = signal(0);
  protected readonly canResend = computed(() => this.cooldown() === 0 && !!this.resendEmail().trim());

  private timer?: ReturnType<typeof setInterval>;

  constructor() {
    inject(DestroyRef).onDestroy(() => clearInterval(this.timer));
  }

  ngOnInit(): void {
    this.resendEmail.set(this.email() ?? '');
    if (this.userId() && this.token()) {
      this.otp.set(this.token()!);
      this.verify();
    }
  }

  verify(): void {
    const userId = this.userId();
    const otp = this.otp().trim();
    if (!userId || !otp) return;
    this.loading.set(true);
    this.errorMessage.set(null);
    this.auth
      .verify(userId, otp)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => this.verified.set(true),
        error: (err) => {
          const e = ApiError.from(err);
          // Đã xác thực từ trước (vd bấm link 2 lần) thì coi như thành công
          if (e.code === 'IDT_ER_018') {
            this.verified.set(true);
            return;
          }
          this.errorMessage.set(e.message);
          this.notify.error(e);
        },
      });
  }

  resend(): void {
    const email = this.resendEmail().trim();
    if (!email) return;
    this.auth.resendOtp(email).subscribe({
      next: () => {
        this.notify.success(`Đã gửi lại mã tới ${email}`);
        this.startCooldown();
      },
      error: (err) => this.notify.error(err),
    });
  }

  private startCooldown(): void {
    this.cooldown.set(RESEND_COOLDOWN_SECONDS);
    clearInterval(this.timer);
    this.timer = setInterval(() => {
      this.cooldown.update((s) => Math.max(0, s - 1));
      if (this.cooldown() === 0) clearInterval(this.timer);
    }, 1000);
  }
}
