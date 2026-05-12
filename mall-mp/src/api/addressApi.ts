import { request } from "./http";
import type { PageData, UserAddressApi } from "@/types";

export const addressApi = {
  getById(id: number) {
    return request<UserAddressApi>({
      url: `/user-address/${id}`,
      method: "GET",
    });
  },
  page(params: { pageNum: number; pageSize: number; userId?: number }) {
    return request<PageData<UserAddressApi>>({
      url: "/user-address/page",
      method: "GET",
      params,
    });
  },
  save(body: UserAddressApi) {
    return request<boolean>({
      url: "/user-address",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  update(body: UserAddressApi) {
    return request<boolean>({
      url: "/user-address",
      method: "PUT",
      data: body as unknown as Record<string, unknown>,
    });
  },
  remove(id: number) {
    return request<boolean>({
      url: `/user-address/${id}`,
      method: "DELETE",
    });
  },
};
