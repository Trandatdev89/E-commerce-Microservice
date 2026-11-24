import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { BRAND_NAME } from './format';

/** Khung 2 cột cho Login / Signup theo Figma: minh họa bên trái, form bên phải */
@Component({
  selector: 'app-auth-shell',
  imports: [MatIconModule],
  template: `
    <div class="container page">
      <div class="shell card">
        <div class="art">
          <div class="art-circle"><mat-icon>{{ icon() }}</mat-icon></div>
          <h2>{{ heading() }}</h2>
          <p>{{ text() }}</p>
          <ul>
            <li><mat-icon>check_circle</mat-icon> Hàng chính hãng, giá tốt mỗi ngày</li>
            <li><mat-icon>check_circle</mat-icon> Theo dõi đơn hàng mọi lúc</li>
            <li><mat-icon>check_circle</mat-icon> Ưu đãi riêng cho thành viên {{ brand }}</li>
          </ul>
        </div>
        <div class="form-side">
          <ng-content />
        </div>
      </div>
    </div>
  `,
  styles: `
    .shell {
      display: grid;
      grid-template-columns: 1fr 1fr;
      max-width: 1000px;
      margin: 0 auto;
      overflow: hidden;
    }
    .art {
      display: flex;
      flex-direction: column;
      justify-content: center;
      padding: 48px;
      background: linear-gradient(150deg, var(--brand-blue-dark), var(--brand-blue));
      color: #fff;
    }
    .art-circle {
      display: grid;
      place-items: center;
      width: 140px;
      height: 140px;
      margin-bottom: 24px;
      border-radius: 50%;
      background: var(--brand-yellow);
      color: var(--brand-dark);
    }
    .art-circle mat-icon {
      font-size: 72px;
      width: 72px;
      height: 72px;
    }
    h2 {
      margin: 0 0 8px;
      font-size: 28px;
      font-weight: 800;
    }
    p {
      margin: 0 0 20px;
      opacity: 0.9;
    }
    ul {
      margin: 0;
      padding: 0;
      list-style: none;
    }
    li {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 4px 0;
    }
    li mat-icon {
      color: var(--brand-yellow);
      font-size: 18px;
      width: 18px;
      height: 18px;
    }
    .form-side {
      padding: 32px 36px;
    }
    @media (max-width: 860px) {
      .shell {
        grid-template-columns: 1fr;
      }
      .art {
        display: none;
      }
      .form-side {
        padding: 20px;
      }
    }
  `,
})
export class AuthShell {
  readonly heading = input('Chào mừng trở lại!');
  readonly text = input('Đăng nhập để mua sắm và theo dõi đơn hàng của bạn.');
  readonly icon = input('shopping_bag');
  protected readonly brand = BRAND_NAME;
}
