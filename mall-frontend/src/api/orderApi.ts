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
  /** 创建成功后返回完整订单（含服务端生成的 orderNo、自增 id） */
  create(body: OrderApi) {
    return resultData<OrderApi>(http.post<ApiResult<OrderApi>>('/order', body));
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