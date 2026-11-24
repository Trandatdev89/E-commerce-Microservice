import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatStepperModule } from '@angular/material/stepper';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ProfileApi } from '../../core/api/apis';
import { ApiError } from '../../core/api/api-error';
import { ProductPublicApi } from '../../core/api/product-api';
import { PurchaseLine } from '../../core/api/product-types';
import { AuthService } from '../../core/auth/auth.service';
import { CartService } from '../../core/cart/cart.service';
import { NotifyService } from '../../core/notify.service';
import { PLACEHOLDER_IMAGE, VndPipe } from '../../shared/format';
import { FREE_SHIPPING_THRESHOLD, SHIPPING_FEE } from '../cart/cart';

/**
 * Luồng đặt hàng theo Figma: Thông tin khách hàng -> Vận chuyển & thanh toán -> Xác nhận.
 * Bước xác nhận gọi POST /product/private/purchase để chốt giá từ DB (không tin giá ở giỏ).
 * TODO(order-service, bước 6): nút "Đặt hàng" sẽ gọi order-service tạo đơn + Saga giữ kho / thanh toán.
 */
@Component({
  selector: 'app-checkout',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatStepperModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatButtonModule,
    MatIconModule,
    VndPipe,
  ],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class Checkout implements OnInit {
  protected readonly cart = inject(CartService);
  private readonly productApi = inject(ProductPublicApi);
  private readonly profileApi = inject(ProfileApi);
  private readonly auth = inject(AuthService);
  private readonly notify = inject(NotifyService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly placeholder = PLACEHOLDER_IMAGE;

  protected readonly paymentMethods = [
    { code: 'COD', name: 'Thanh toán khi nhận hàng (COD)', icon: 'payments' },
    { code: 'VNPAY', name: 'VNPAY (ATM / Visa / QR)', icon: 'qr_code_2' },
    { code: 'MOMO', name: 'Ví MoMo', icon: 'account_balance_wallet' },
    { code: 'BANK_TRANSFER', name: 'Chuyển khoản ngân hàng', icon: 'account_balance' },
  ];

  protected readonly customerForm = this.fb.group({
    fullName: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern(/^(0|\+84)\d{9,10}$/)]],
    email: ['', [Validators.required, Validators.email]],
    address: ['', Validators.required],
    note: [''],
  });

  protected readonly paymentForm = this.fb.group({
    method: ['COD', Validators.required],
  });

  /** Kết quả chốt giá từ backend */
  protected readonly lines = signal<PurchaseLine[]>([]);
  protected readonly confirming = signal(false);
  protected readonly confirmError = signal<string | null>(null);
  protected readonly placed = signal(false);

  protected readonly confirmedSubtotal = computed(() => this.lines().reduce((s, l) => s + l.lineTotal, 0));
  protected readonly shipping = computed(() => (this.confirmedSubtotal() >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_FEE));
  /** Giá ở giỏ khác giá chốt -> báo cho khách */
  protected readonly priceChanged = computed(() =>
    this.lines().some((l) => this.cart.items().find((i) => i.skuId === l.skuId)?.price !== l.unitPrice),
  );

  ngOnInit(): void {
    if (this.cart.items().length === 0) {
      this.router.navigate(['/cart']);
      return;
    }
    const userId = this.auth.claims()?.userId;
    if (userId) {
      this.profileApi.getByUserId(userId).subscribe({
        next: (p) =>
          this.customerForm.patchValue({
            fullName: `${p.lastName} ${p.firstName}`.trim(),
            phone: p.phone ?? '',
            email: p.email,
            address: p.address ?? '',
          }),
        error: () => {
          /* không có hồ sơ thì khách tự nhập */
        },
      });
    }
  }

  methodName(code: string): string {
    return this.paymentMethods.find((m) => m.code === code)?.name ?? code;
  }

  /** Vào bước xác nhận: chốt giá với product-service */
  confirmPrices(): void {
    this.confirming.set(true);
    this.confirmError.set(null);
    this.productApi
      .purchase(this.cart.items().map((i) => ({ skuId: i.skuId, quantity: i.quantity })))
      .pipe(finalize(() => this.confirming.set(false)))
      .subscribe({
        next: (lines) => this.lines.set(lines),
        error: (err) => {
          const e = ApiError.from(err);
          this.confirmError.set(
            e.status === 403 ? 'Tài khoản của bạn không có quyền đặt hàng (cần role CLIENT).' : e.message,
          );
          this.notify.error(e);
        },
      });
  }

  placeOrder(): void {
    // TODO(order-service): POST /order/private/orders { items, shipping, paymentMethod } -> Saga
    this.placed.set(true);
    this.notify.success('Đã xác nhận đơn hàng (demo) - chức năng tạo đơn sẽ làm ở order-service');
  }
}
