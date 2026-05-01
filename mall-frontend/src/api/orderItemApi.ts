import { http, resultData } from './http';
import type { ApiResult, OrderItemApi, PageData } from './types';

/**
 * 与 `order-service` 的 `OrderItemController`（`/api/order-item`）对齐。
 */
export const orderItemApi = {
  page(params: { pageNum: number; pageSize: number; orderNo?: string; orderId?: number }) {
    return resultData<PageData<OrderItemApi>>(
      http.get<ApiResult<PageData<OrderItemApi>>>(`/order-item/page`, { params })
    );
  },
  save(body: OrderItemApi) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/order-item', body));
  },
  getById(id: number) {
    return resultData<OrderItemApi>(http.get<ApiResult<OrderItemApi>>(`/order-item/${id}`));
  },
  update(body: OrderItemApi) {
    return resultData<boolean>(http.put<ApiResult<boolean>>('/order-item', body));
  },
  delete(id: number) {
    return resultData<boolean>(http.delete<ApiResult<boolean>>(`/order-item/${id}`));
  }
};
