import { http, resultData } from './http';
import type { ApiResult, PageData, ProductApi, ProductCategoryApi } from './types';

export const productApi = {
  productPage(params: {
    pageNum: number;
    pageSize: number;
    name?: string;
    categoryId?: number;
    status?: number;
  }) {
    return resultData<PageData<ProductApi>>(
      http.get<ApiResult<PageData<ProductApi>>>('/product/page', { params })
    );
  },
  productDetail(id: number) {
    return resultData<ProductApi>(http.get<ApiResult<ProductApi>>(`/product/${id}`));
  },
  categoryPage(params: { pageNum: number; pageSize: number; parentId?: number; status?: number }) {
    return resultData<PageData<ProductCategoryApi>>(
      http.get<ApiResult<PageData<ProductCategoryApi>>>(`/product-category/page`, { params })
    );
  }
};
