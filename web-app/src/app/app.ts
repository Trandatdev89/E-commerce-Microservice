import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** Gốc ứng dụng: chỉ chứa router-outlet, khung trang nằm ở StoreLayout (khách) và AdminLayout (quản trị) */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
})
export class App {}
