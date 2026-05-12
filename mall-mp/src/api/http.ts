import type { ApiResult } from "@/types";

const USER_TOKEN_KEY = "userToken";

function getBaseUrl(): string {
  const v = import.meta.env.VITE_API_BASE as string | undefined;
  return (v && v.trim().replace(/\/$/, "")) || "http://localhost:8080/api";
}

let warnedLocalhostOnMp = false;

/** 真机上的小程序里 localhost 指向手机自身，请求永远到不了电脑上的网关。 */
function warnLocalhostOnMiniProgram(base: string) {
  if (warnedLocalhostOnMp || !import.meta.env.DEV) return;
  if (!/localhost|127\.0\.0\.1/i.test(base)) return;
  try {
    const platform = uni.getSystemInfoSync().uniPlatform || "";
    if (!/^mp-/.test(platform)) return;
    warnedLocalhostOnMp = true;
    console.warn(
      "[mall-mp] 当前 API 为 localhost，真机上的小程序无法访问本机服务。请把 VITE_API_BASE 改为电脑局域网 IP，例如 http://192.168.1.8:8080/api（可用 .env.development.local 覆盖）。",
    );
  } catch {
    /* ignore */
  }
}

function buildQuery(params?: Record<string, string | number | boolean | undefined | null>): string {
  if (!params) return "";
  const parts: string[] = [];
  Object.entries(params).forEach(([k, v]) => {
    if (v === undefined || v === null) return;
    parts.push(`${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`);
  });
  return parts.length ? `?${parts.join("&")}` : "";
}

function extractMessage(body: unknown): string {
  if (body == null || typeof body !== "object") return "";
  const o = body as Record<string, unknown>;
  const m = o.message;
  if (typeof m === "string" && m.trim()) return m;
  const msg = o.msg;
  if (typeof msg === "string" && msg.trim()) return msg;
  return "";
}

export function getToken(): string {
  try {
    return uni.getStorageSync(USER_TOKEN_KEY) as string;
  } catch {
    return "";
  }
}

export function setToken(t: string | null) {
  try {
    if (t) {
      uni.setStorageSync(USER_TOKEN_KEY, t);
    } else {
      uni.removeStorageSync(USER_TOKEN_KEY);
    }
  } catch {
    /* ignore */
  }
}

export async function request<T>(opts: {
  url: string;
  method?: "GET" | "POST" | "PUT" | "DELETE";
  data?: Record<string, unknown>;
  params?: Record<string, string | number | boolean | undefined | null>;
}): Promise<T> {
  const base = getBaseUrl();
  warnLocalhostOnMiniProgram(base);
  const path = opts.url.startsWith("/") ? opts.url : `/${opts.url}`;
  const query = opts.method === "GET" || !opts.method ? buildQuery(opts.params as Record<string, string | number | boolean | undefined | null> | undefined) : "";
  const url = `${base}${path}${query}`;
  const token = getToken();
  const fullUrlForLog = opts.method === "GET" || !opts.method ? url : `${base}${path}`;

  return new Promise<T>((resolve, reject) => {
    uni.request({
      url: opts.method === "GET" || !opts.method ? url : `${base}${path}`,
      method: (opts.method || "GET") as "GET" | "POST" | "PUT" | "DELETE",
      data: opts.method && opts.method !== "GET" ? opts.data : undefined,
      header: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      success: (res) => {
        if (res.statusCode !== 200) {
          reject(new Error(`HTTP ${res.statusCode}`));
          return;
        }
        const body = res.data as ApiResult<T>;
        if (body == null || typeof body !== "object") {
          reject(new Error("响应格式错误"));
          return;
        }
        if ("code" in body && body.code !== 200) {
          reject(new Error(extractMessage(body) || "业务错误"));
          return;
        }
        resolve(body.data);
      },
      fail: (err) => {
        const msg = err.errMsg || "网络请求失败";
        if (import.meta.env.DEV) {
          console.warn("[mall-mp] request fail", { url: fullUrlForLog, method: opts.method || "GET", errMsg: msg });
        }
        reject(
          new Error(
            import.meta.env.DEV ? `${msg}（${fullUrlForLog}）` : msg,
          ),
        );
      },
    });
  });
}

export async function resultData<T>(p: Promise<T>): Promise<T> {
  return p;
}
