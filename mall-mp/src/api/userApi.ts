import { request } from "./http";
import type { UserLoginRequest, UserLoginResponse, UserRegisterRequest, UserResetPasswordRequest } from "@/types";

export const userApi = {
  login(body: UserLoginRequest) {
    return request<UserLoginResponse>({
      url: "/user-info/login",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  register(body: UserRegisterRequest) {
    return request<boolean>({
      url: "/user-info/register",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  resetPassword(body: UserResetPasswordRequest) {
    return request<boolean>({
      url: "/user-info/reset-password",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  sendEmailCode(body: { email: string }) {
    return request<boolean>({
      url: "/email-code/send",
      method: "POST",
      data: body as unknown as Record<string, unknown>,
    });
  },
  status() {
    return request<boolean>({
      url: "/user-info/status",
      method: "GET",
    });
  },
  logout() {
    return request<boolean>({
      url: "/user-info/logout",
      method: "GET",
    });
  },
};
