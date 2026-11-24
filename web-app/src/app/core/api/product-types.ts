/** Kiểu dữ liệu của product-service (khớp DTO bên Java) */

export type ProductStatus = 'DRAFT' | 'ACTIVE' | 'HIDDEN';
export type SkuStatus = 'ACTIVE' | 'INACTIVE';
export type ProductSort = 'NEWEST' | 'PRICE_ASC' | 'PRICE_DESC' | 'NAME_ASC';

/** PageResponse trong common-core */
export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Category {
  id: number;
  parentId: number | null;
  name: string;
  slug: string;
  imageUrl: string | null;
  sortOrder: number;
  isActive: boolean;
  children: Category[];
}

export interface Brand {
  id: number;
  name: string;
  slug: string;
  logoUrl: string | null;
  isActive: boolean;
}

export interface AttributeValue {
  id: number;
  attributeId: number;
  value: string;
  sortOrder: number;
  isActive: boolean;
}

export interface Attribute {
  id: number;
  code: string;
  name: string;
  sortOrder: number;
  isActive: boolean;
  values: AttributeValue[];
}

export interface ProductSummary {
  id: number;
  name: string;
  slug: string;
  status: ProductStatus;
  imageUrl: string | null;
  minPrice: number | null;
  maxPrice: number | null;
  categoryId: number;
  categoryName: string;
  brandId: number | null;
  brandName: string | null;
  createdAt: string;
}

export interface ProductImage {
  id: number;
  url: string;
  skuId: number | null;
  sortOrder: number;
}

export interface SkuAttribute {
  attributeId: number;
  attributeCode: string;
  attributeName: string;
  valueId: number;
  value: string;
}

export interface Sku {
  id: number;
  productId: number;
  productName: string;
  skuCode: string;
  name: string;
  price: number;
  compareAtPrice: number | null;
  weightGram: number | null;
  status: SkuStatus;
  imageUrl: string | null;
  attributes: SkuAttribute[];
}

/** Các lựa chọn biến thể của sản phẩm, vd Màu sắc: [Đen, Trắng] */
export interface VariantOption {
  attributeId: number;
  attributeCode: string;
  attributeName: string;
  values: AttributeValue[];
}

export interface ProductDetail {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  status: ProductStatus;
  minPrice: number | null;
  maxPrice: number | null;
  categoryId: number;
  categoryName: string;
  categoryPath: Category[];
  brandId: number | null;
  brandName: string | null;
  images: ProductImage[];
  skus: Sku[];
  options: VariantOption[];
  createdAt: string;
  updatedAt: string | null;
}

export interface ProductQuery {
  keyword?: string;
  categoryId?: number;
  brandId?: number;
  minPrice?: number;
  maxPrice?: number;
  attributeValueIds?: number[];
  status?: ProductStatus;
  sort?: ProductSort;
  page?: number;
  size?: number;
}

export interface PurchaseLine {
  skuId: number;
  skuCode: string;
  productId: number;
  productName: string;
  skuName: string;
  imageUrl: string | null;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
}

// ---- request (quản trị)

export interface ProductPayload {
  name: string;
  description?: string | null;
  categoryId: number;
  brandId?: number | null;
}

export interface SkuPayload {
  skuCode: string;
  name: string;
  price: number;
  compareAtPrice?: number | null;
  weightGram?: number | null;
  attributeValueIds: number[];
}

export interface ProductImagePayload {
  url: string;
  skuId?: number | null;
  sortOrder?: number | null;
}

export interface CategoryPayload {
  parentId?: number | null;
  name: string;
  imageUrl?: string | null;
  sortOrder?: number | null;
  isActive?: boolean;
}

export interface BrandPayload {
  name: string;
  logoUrl?: string | null;
  isActive?: boolean;
}

export interface AttributePayload {
  code: string;
  name: string;
  sortOrder?: number | null;
  isActive?: boolean;
}

export interface AttributeValuePayload {
  value: string;
  sortOrder?: number | null;
  isActive?: boolean;
}
