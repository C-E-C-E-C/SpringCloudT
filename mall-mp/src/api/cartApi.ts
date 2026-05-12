import { request } from "./http";
import type { CartApi, PageData } from "@/types";

export const cartApi = {
  page(params: { pageNum: number; pageSize: number; userId?: number; selected?: number }) {
    return request<PageData<CartApi>>({
      url: "/cart/page",
      method: "GET",
      params,
    });
  },
  add(body: CartApi) {
    return request<boolean>({
      url: "/cart",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  update(body: CartApi) {
    return request<boolean>({
      url: "/cart",
      method: "PUT",
      data: body as unknown as Record<string, unknown>,
    });
  },
  remove(id: number) {
    return request<boolean>({
      url: `/cart/${id}`,
      method: "DELETE",
    });
  },
};
