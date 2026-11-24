import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ProductPublicApi } from '../../core/api/product-api';
import { ProductSummary } from '../../core/api/product-types';
import { CatalogStore } from '../../core/catalog.store';
import { NotifyService } from '../../core/notify.service';
import { ProductGrid } from '../../shared/product-grid';
import { categoryIcon } from '../../shared/format';

interface HeroSlide {
  eyebrow: string;
  title: string;
  subtitle: string;
  icon: string;
  link: unknown[];
  query?: Record<string, unknown>;
  theme: 'blue' | 'dark' | 'orange';
}

@Component({
  selector: 'app-home',
  imports: [RouterLink, MatIconModule, ProductGrid],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home implements OnInit {
  private readonly api = inject(ProductPublicApi);
  private readonly notify = inject(NotifyService);
  protected readonly catalog = inject(CatalogStore);

  // ---- banner chạy
  protected readonly slides: HeroSlide[] = [
    {
      eyebrow: 'Ưu đãi điện thoại mỗi ngày',
      title: 'SMARTPHONE CHÍNH HÃNG',
      subtitle: 'Giảm đến 30% · Trả góp 0%',
      icon: 'smartphone',
      link: ['/products'],
      query: { sort: 'PRICE_ASC' },
      theme: 'blue',
    },
    {
      eyebrow: 'Laptop cho học tập & làm việc',
      title: 'LAPTOP GIÁ TỐT',
      subtitle: 'Tặng balo + chuột không dây',
      icon: 'laptop_mac',
      link: ['/products'],
      theme: 'dark',
    },
    {
      eyebrow: 'Bộ sưu tập mới',
      title: 'THỜI TRANG MÙA MỚI',
      subtitle: 'Mua 2 giảm thêm 10%',
      icon: 'checkroom',
      link: ['/products'],
      query: { sort: 'NEWEST' },
      theme: 'orange',
    },
  ];
  protected readonly slideIndex = signal(0);

  // ---- đếm ngược "deal trong ngày" tới 23:59:59
  private readonly now = signal(Date.now());
  protected readonly countdown = computed(() => {
    const end = new Date(this.now());
    end.setHours(23, 59, 59, 999);
    const s = Math.max(0, Math.floor((end.getTime() - this.now()) / 1000));
    return [Math.floor(s / 3600), Math.floor((s % 3600) / 60), s % 60].map((n) => String(n).padStart(2, '0'));
  });

  protected readonly features = [
    { icon: 'local_shipping', title: 'Miễn phí vận chuyển', text: 'Cho đơn từ 500.000 ₫' },
    { icon: 'autorenew', title: 'Đổi trả 7 ngày', text: 'Nếu sản phẩm lỗi' },
    { icon: 'verified_user', title: 'Thanh toán an toàn', text: 'COD, VNPAY, MoMo' },
    { icon: 'support_agent', title: 'Hỗ trợ 24/7', text: 'Hotline 1900 1234' },
  ];

  protected readonly promos = [
    { title: 'Phụ kiện công nghệ', text: 'Giảm đến 50%', icon: 'headphones', theme: 'dark' },
    { title: 'Đồng hồ thông minh', text: 'Chỉ từ 990.000 ₫', icon: 'watch', theme: 'yellow' },
    { title: 'Thời trang nam nữ', text: 'Mua 2 giảm 10%', icon: 'checkroom', theme: 'peach' },
  ];

  protected readonly newest = signal<ProductSummary[]>([]);
  protected readonly cheapest = signal<ProductSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly loadError = signal(false);
  protected readonly categoryIcon = categoryIcon;

  constructor() {
    const destroyRef = inject(DestroyRef);
    const clock = setInterval(() => this.now.set(Date.now()), 1000);
    const slider = setInterval(() => this.next(), 6000);
    destroyRef.onDestroy(() => {
      clearInterval(clock);
      clearInterval(slider);
    });
  }

  ngOnInit(): void {
    this.api.search({ sort: 'NEWEST', size: 5 }).subscribe({
      next: (page) => {
        this.newest.set(page.content);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.loadError.set(true);
        this.notify.error(err);
      },
    });
    this.api.search({ sort: 'PRICE_ASC', size: 10 }).subscribe({
      next: (page) => this.cheapest.set(page.content),
      error: () => this.cheapest.set([]),
    });
  }

  next(): void {
    this.slideIndex.update((i) => (i + 1) % this.slides.length);
  }

  prev(): void {
    this.slideIndex.update((i) => (i - 1 + this.slides.length) % this.slides.length);
  }
}
