import { Injectable, inject } from '@angular/core';
import { ApiClient, Params } from './api-client';
import {
  Attribute,
  AttributePayload,
  AttributeValue,
  AttributeValuePayload,
  Brand,
  BrandPayload,
  Category,
  CategoryPayload,
  PageResponse,
  ProductDetail,
  ProductImage,
  ProductImagePayload,
  ProductPayload,
  ProductQuery,
  ProductStatus,
  ProductSummary,
  PurchaseLine,
  Sku,
  SkuPayload,
  SkuStatus,
} from './product-types';

const PUBLIC = '/product/public';
const PRIVATE = '/product/private';

/** Bỏ các tham số rỗng để query string gọn (Spring bind null cho field không có) */
function toParams(query: ProductQuery): Params {
  const params: Params = {};
  for (const [key, value] of Object.entries(query)) {
    if (value === undefined || value === null || value === '') continue;
    if (Array.isArray(value)) {
      if (value.length) params[key] = value;
    } else {
      params[key] = value as string | number;
    }
  }
  return params;
}

/** API công khai cho khách (không cần đăng nhập) - gateway cho qua /product/public/** */
@Injectable({ providedIn: 'root' })
export class ProductPublicApi {
  private readonly api = inject(ApiClient);

  search(query: ProductQuery) {
    return this.api.get<PageResponse<ProductSummary>>(`${PUBLIC}/products`, toParams(query));
  }

  getBySlug(slug: string) {
    return this.api.get<ProductDetail>(`${PUBLIC}/products/slug/${encodeURIComponent(slug)}`);
  }

  getById(id: number) {
    return this.api.get<ProductDetail>(`${PUBLIC}/products/${id}`);
  }

  /** Lấy giá / trạng thái mới nhất của các SKU trong giỏ */
  skus(ids: number[]) {
    return this.api.get<Sku[]>(`${PUBLIC}/skus`, { ids });
  }

  categoryTree() {
    return this.api.get<Category[]>(`${PUBLIC}/categories`);
  }

  brands() {
    return this.api.get<Brand[]>(`${PUBLIC}/brands`);
  }

  attributes() {
    return this.api.get<Attribute[]>(`${PUBLIC}/attributes`);
  }

  /** Chốt giá trước khi đặt hàng (cần đăng nhập, role CLIENT/ADMIN) */
  purchase(lines: { skuId: number; quantity: number }[]) {
    return this.api.post<PurchaseLine[]>(`${PRIVATE}/purchase`, lines);
  }
}

/** API quản trị (ADMIN, SELLER) */
@Injectable({ providedIn: 'root' })
export class ProductAdminApi {
  private readonly api = inject(ApiClient);

  // ---- sản phẩm
  search(query: ProductQuery) {
    return this.api.get<PageResponse<ProductSummary>>(`${PRIVATE}/products`, toParams(query));
  }

  get(id: number) {
    return this.api.get<ProductDetail>(`${PRIVATE}/products/${id}`);
  }

  create(payload: ProductPayload) {
    return this.api.post<ProductDetail>(`${PRIVATE}/products`, payload);
  }

  update(id: number, payload: ProductPayload) {
    return this.api.put<ProductDetail>(`${PRIVATE}/products/${id}`, payload);
  }

  changeStatus(id: number, status: ProductStatus) {
    return this.api.patch<ProductDetail>(`${PRIVATE}/products/${id}/status`, { status });
  }

  // ---- SKU
  skus(productId: number) {
    return this.api.get<Sku[]>(`${PRIVATE}/products/${productId}/skus`);
  }

  createSku(productId: number, payload: SkuPayload) {
    return this.api.post<Sku>(`${PRIVATE}/products/${productId}/skus`, payload);
  }

  updateSku(skuId: number, payload: SkuPayload) {
    return this.api.put<Sku>(`${PRIVATE}/skus/${skuId}`, payload);
  }

  changeSkuStatus(skuId: number, status: SkuStatus) {
    return this.api.patch<Sku>(`${PRIVATE}/skus/${skuId}/status`, { status });
  }

  // ---- ảnh (TODO file-service: hiện nhận URL ảnh có sẵn)
  addImage(productId: number, payload: ProductImagePayload) {
    return this.api.post<ProductImage>(`${PRIVATE}/products/${productId}/images`, payload);
  }

  deleteImage(productId: number, imageId: number) {
    return this.api.delete<void>(`${PRIVATE}/products/${productId}/images/${imageId}`);
  }

  // ---- danh mục (ADMIN)
  categoryTree() {
    return this.api.get<Category[]>(`${PRIVATE}/categories/tree`);
  }

  createCategory(payload: CategoryPayload) {
    return this.api.post<Category>(`${PRIVATE}/categories`, payload);
  }

  updateCategory(id: number, payload: CategoryPayload) {
    return this.api.put<Category>(`${PRIVATE}/categories/${id}`, payload);
  }

  deactivateCategory(id: number) {
    return this.api.delete<void>(`${PRIVATE}/categories/${id}`);
  }

  // ---- thương hiệu (ADMIN)
  brands() {
    return this.api.get<Brand[]>(`${PRIVATE}/brands`);
  }

  createBrand(payload: BrandPayload) {
    return this.api.post<Brand>(`${PRIVATE}/brands`, payload);
  }

  updateBrand(id: number, payload: BrandPayload) {
    return this.api.put<Brand>(`${PRIVATE}/brands/${id}`, payload);
  }

  deactivateBrand(id: number) {
    return this.api.delete<void>(`${PRIVATE}/brands/${id}`);
  }

  // ---- thuộc tính (ADMIN)
  attributes() {
    return this.api.get<Attribute[]>(`${PRIVATE}/attributes`);
  }

  createAttribute(payload: AttributePayload) {
    return this.api.post<Attribute>(`${PRIVATE}/attributes`, payload);
  }

  updateAttribute(id: number, payload: AttributePayload) {
    return this.api.put<Attribute>(`${PRIVATE}/attributes/${id}`, payload);
  }

  addValue(attributeId: number, payload: AttributeValuePayload) {
    return this.api.post<AttributeValue>(`${PRIVATE}/attributes/${attributeId}/values`, payload);
  }

  updateValue(valueId: number, payload: AttributeValuePayload) {
    return this.api.put<AttributeValue>(`${PRIVATE}/attribute-values/${valueId}`, payload);
  }

  deactivateValue(valueId: number) {
    return this.api.delete<void>(`${PRIVATE}/attribute-values/${valueId}`);
  }
}
