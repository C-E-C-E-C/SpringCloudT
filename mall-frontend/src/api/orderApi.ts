import { http, resultData } from './http';
import type { ApiResult, OrderApi, PageData } from './types';

export const orderApi = {
  page(params: {
    pageNum: number;
    pageSize: number;
    orderNo?: string;
    userId?: number;
    status?: number;
  }) {
    return resultData<PageData<OrderApi>>(
      http.get<ApiResult<PageData<OrderApi>>>(`/order/page`, { params })
    );
  },
  create(body: OrderApi) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/order', body));
  },
  getById(id: number) {
    return resultData<OrderApi>(http.get<ApiResult<OrderApi>>(`/order/${id}`));
  },
  update(body: OrderApi) {
    return resultData<boolean>(http.put<ApiResult<boolean>>('/order', body));
  },
  delete(id: number) {
    return resultData<boolean>(http.delete<ApiResult<boolean>>(`/order/${id}`));
  }
};
