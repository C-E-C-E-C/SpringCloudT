import { userApi } from "@/api/userApi";
import type { UserLoginResponse, UserRegisterRequest, UserResetPasswordRequest } from "@/types";
import { useAuthStore } from "@/store/auth";
import { useCartStore } from "@/store/cart";

export async function login(username: string, password: string): Promise<UserLoginResponse> {
  const res = await userApi.login({
    username: username.trim(),
    password,
  });
  const auth = useAuthStore();
  auth.setSession(res.token, res.userId, res.username, res.nickname);
  return res;
}

export async function mergeGuestCartAfterLogin(): Promise<void> {
  const cart = useCartStore();
  await cart.mergeGuestCartToServer();
}

export function sendEmailCode(email: string) {
  return userApi.sendEmailCode({ email: email.trim() });
}

export function register(body: UserRegisterRequest) {
  return userApi.register(body);
}

export function resetPassword(body: UserResetPasswordRequest) {
  return userApi.resetPassword(body);
}
