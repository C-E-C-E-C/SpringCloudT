import { http, resultData } from './http';
import type { ApiResult, CartApi, PageData } from './types';

export const cartApi = {
  page(params: {
    pageNum: number;
    pageSize: number;
    userId?: number;
    selected?: number;
  }) {
    return resultData<PageData<CartApi>>(
      http.get<ApiResult<PageData<CartApi>>>(`/cart/page`, { params })
    );
  },
  add(body: CartApi) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/cart', body));
  },
  update(body: CartApi) {
    return resultData<boolean>(http.put<ApiResult<boolean>>('/cart', body));
  },
  remove(id: number) {
    return resultData<boolean>(http.delete<ApiResult<boolean>>(`/cart/${id}`));
  }
};
