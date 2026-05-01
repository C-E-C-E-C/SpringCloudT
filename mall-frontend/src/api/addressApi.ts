import { http, resultData } from './http';
import type { ApiResult, PageData, UserAddressApi } from './types';

export const addressApi = {
  getById(id: number) {
    return resultData<UserAddressApi>(http.get<ApiResult<UserAddressApi>>(`/user-address/${id}`));
  },
  page(params: { pageNum: number; pageSize: number; userId?: number }) {
    return resultData<PageData<UserAddressApi>>(
      http.get<ApiResult<PageData<UserAddressApi>>>(`/user-address/page`, { params })
    );
  },
  save(body: UserAddressApi) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/user-address', body));
  },
  update(body: UserAddressApi) {
    return resultData<boolean>(http.put<ApiResult<boolean>>('/user-address', body));
  },
  remove(id: number) {
    return resultData<boolean>(http.delete<ApiResult<boolean>>(`/user-address/${id}`));
  }
};
