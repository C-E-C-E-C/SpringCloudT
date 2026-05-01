import axios, { type AxiosError } from 'axios';
import type { ApiResult } from './types';

const USER_TOKEN_KEY = 'userToken';

/**
 * 统一带 `/api` 前缀，与 Vite 代理、网关一致。
 * Sa-Token：与普通 mall-admin 一致，使用 `Authorization: Bearer {token}`。
 */
export const http = axios.create({
  baseURL: '/api',
  timeout: 30000
});

function extractApiMessage(body: unknown): string {
  if (body == null || typeof body !== 'object') {
    return '';
  }
  const obj = body as Record<string, unknown>;
  const message = obj.message;
  if (typeof message === 'string' && message.trim().length > 0) {
    return message;
  }
  const msg = obj.msg;
  if (typeof msg === 'string' && msg.trim().length > 0) {
    return msg;
  }
  return '';
}

/** 后端返回 HTTP 异常体时尽力解析可读文案 */
function extractAxiosErrorMessage(err: AxiosError): string {
  const data = err.response?.data as unknown;
  if (data != null && typeof data === 'object') {
    const fromBody = extractApiMessage(data);
    if (fromBody) {
      return fromBody;
    }
  }
  if (err.code === 'ECONNABORTED') {
    return '请求超时，请稍后重试';
  }
  if (!err.response) {
    return '无法连接服务器，请检查网络或网关是否可用';
  }
  return err.message || '请求失败';
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(USER_TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResult<unknown>;
    if (body == null) {
      return response;
    }
    if (typeof body === 'object' && 'code' in body && (body as ApiResult<unknown>).code !== 200) {
      return Promise.reject(new Error(extractApiMessage(body) || '业务错误'));
    }
    return response;
  },
  (err: AxiosError) => Promise.reject(new Error(extractAxiosErrorMessage(err)))
);

export function getToken() {
  return localStorage.getItem(USER_TOKEN_KEY);
}

export function setToken(t: string | null) {
  if (t) {
    localStorage.setItem(USER_TOKEN_KEY, t);
  } else {
    localStorage.removeItem(USER_TOKEN_KEY);
  }
}

export async function resultData<T>(
  req: Promise<import('axios').AxiosResponse<ApiResult<T>>>
): Promise<T> {
  const res = await req;
  const b = res.data;
  if (b.code !== 200) {
    return Promise.reject(new Error(extractApiMessage(b) || '请求失败'));
  }
  return b.data;
}

export function isApiResult(x: unknown): x is ApiResult<unknown> {
  return (
    x !== null && typeof x === 'object' && 'code' in (x as object) && 'data' in (x as object)
  );
}
