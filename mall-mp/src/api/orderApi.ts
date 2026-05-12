import { request } from "./http";
import type { OrderApi, PageData } from "@/types";

export const orderApi = {
  page(params: {
    pageNum: number;
    pageSize: number;
    orderNo?: string;
    userId?: number;
    status?: number;
  }) {
    return request<PageData<OrderApi>>({
      url: "/order/page",
      method: "GET",
      params,
    });
  },
  create(body: Record<string, unknown>) {
    return request<OrderApi>({
      url: "/order",
      method: "POST",
      data: body,
    });
  },
  getById(id: number) {
    return request<OrderApi>({
      url: `/order/${id}`,
      method: "GET",
    });
  },
  update(body: Record<string, unknown>) {
    return request<boolean>({
      url: "/order",
      method: "PUT",
      data: body,
    });
  },
  delete(id: number) {
    return request<boolean>({
      url: `/order/${id}`,
      method: "DELETE",
    });
  },
};