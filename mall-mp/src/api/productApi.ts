import { request } from "./http";
import type { PageData, ProductApi, ProductCategoryApi } from "@/types";

export const productApi = {
  productPage(params: {
    pageNum: number;
    pageSize: number;
    name?: string;
    categoryId?: number;
    status?: number;
  }) {
    return request<PageData<ProductApi>>({
      url: "/product/page",
      method: "GET",
      params,
    });
  },
  productDetail(id: number) {
    return request<ProductApi>({
      url: `/product/${id}`,
      method: "GET",
    });
  },
  categoryPage(params: { pageNum: number; pageSize: number; parentId?: number; status?: number }) {
    return request<PageData<ProductCategoryApi>>({
      url: "/product-category/page",
      method: "GET",
      params,
    });
  },
};
