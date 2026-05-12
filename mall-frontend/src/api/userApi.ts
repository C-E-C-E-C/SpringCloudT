import { http, resultData } from './http';
import type { ApiResult, UserLoginRequest, UserLoginResponse, UserRegisterRequest, UserResetPasswordRequest } from './types';

export const userApi = {
  login(body: UserLoginRequest) {
    return resultData<UserLoginResponse>(http.post<ApiResult<UserLoginResponse>>('/user-info/login', body));
  },
  register(body: UserRegisterRequest) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/user-info/register', body));
  },
  resetPassword(body: UserResetPasswordRequest) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/user-info/reset-password', body));
  },
  sendEmailCode(body: { email: string }) {
    return resultData<boolean>(http.post<ApiResult<boolean>>('/email-code/send', body));
  },
  status() {
    return resultData<boolean>(http.get<ApiResult<boolean>>('/user-info/status'));
  },
  logout() {
    return resultData<boolean>(http.get<ApiResult<boolean>>('/user-info/logout'));
  }
};
