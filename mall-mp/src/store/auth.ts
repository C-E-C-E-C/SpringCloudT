import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { getToken, setToken, userApi } from "@/api";

const USER_ID_KEY = "userId";
const NICK_KEY = "nickname";
const USERNAME_KEY = "username";

function readStorage(k: string): string {
  try {
    return (uni.getStorageSync(k) as string) || "";
  } catch {
    return "";
  }
}

function readNum(k: string): number | null {
  const s = readStorage(k);
  if (!s) return null;
  const n = parseInt(s, 10);
  return Number.isNaN(n) ? null : n;
}

export const useAuthStore = defineStore("auth", () => {
  const token = ref<string>(getToken());
  const userId = ref<number | null>(readNum(USER_ID_KEY));
  const nickname = ref<string>(readStorage(NICK_KEY) || "");
  const username = ref<string>(readStorage(USERNAME_KEY) || "");

  const isLoggedIn = computed(() => {
    const tok = token.value;
    const uid = userId.value;
    return !!tok && uid != null;
  });

  function setSession(t: string, uid: number, _username: string, _nickname: string) {
    setToken(t);
    token.value = t;
    userId.value = uid;
    uni.setStorageSync(USER_ID_KEY, String(uid));
    username.value = _username;
    uni.setStorageSync(USERNAME_KEY, _username);
    nickname.value = _nickname;
    uni.setStorageSync(NICK_KEY, _nickname);
  }

  async function logout() {
    try {
      await userApi.logout();
    } catch {
      /* 忽略 */
    }
    clear();
  }

  function clear() {
    setToken(null);
    try {
      uni.removeStorageSync(USER_ID_KEY);
      uni.removeStorageSync(NICK_KEY);
      uni.removeStorageSync(USERNAME_KEY);
    } catch {
      /* ignore */
    }
    token.value = "";
    userId.value = null;
    nickname.value = "";
    username.value = "";
  }

  return { token, userId, nickname, username, isLoggedIn, setSession, logout, clear };
});
