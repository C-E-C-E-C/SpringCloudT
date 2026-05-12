import { request } from "./http";
import type { OrderItemApi, PageData } from "@/types";

export const orderItemApi = {
  page(params: { pageNum: number; pageSize: number; orderNo?: string; orderId?: number }) {
    return request<PageData<OrderItemApi>>({
      url: "/order-item/page",
      method: "GET",
      params,
    });
  },
  save(body: OrderItemApi) {
    return request<boolean>({
      url: "/order-item",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  getById(id: number) {
    return request<OrderItemApi>({
      url: `/order-item/${id}`,
      method: "GET",
    });
  },
  update(body: OrderItemApi) {
    return request<boolean>({
      url: "/order-item",
      method: "PUT",
      data: body as unknown as Record<string, unknown>,
    });
  },
  delete(id: number) {
    return request<boolean>({
      url: `/order-item/${id}`,
      method: "DELETE",
    });
  },
};
