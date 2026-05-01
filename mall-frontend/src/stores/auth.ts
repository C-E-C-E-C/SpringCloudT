import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { setToken, getToken, userApi } from '../api';

const USER_ID_KEY = 'userId';
const NICK_KEY = 'nickname';
const USERNAME_KEY = 'username';

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getToken());
  const userId = ref<number | null>(readNum(USER_ID_KEY));
  const nickname = ref<string | null>(localStorage.getItem(NICK_KEY));
  const username = ref<string | null>(localStorage.getItem(USERNAME_KEY));

  const isLoggedIn = computed(() => !!getToken() && userId.value != null);

  function readNum(k: string): number | null {
    const s = localStorage.getItem(k);
    if (s == null) {
      return null;
    }
    const n = parseInt(s, 10);
    return Number.isNaN(n) ? null : n;
  }

  function setSession(
    t: string,
    uid: number,
    _username: string,
    _nickname: string
  ) {
    setToken(t);
    token.value = t;
    userId.value = uid;
    localStorage.setItem(USER_ID_KEY, String(uid));
    username.value = _username;
    localStorage.setItem(USERNAME_KEY, _username);
    nickname.value = _nickname;
    localStorage.setItem(NICK_KEY, _nickname);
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
    localStorage.removeItem(USER_ID_KEY);
    localStorage.removeItem(NICK_KEY);
    localStorage.removeItem(USERNAME_KEY);
    token.value = null;
    userId.value = null;
    nickname.value = null;
    username.value = null;
  }

  return { token, userId, nickname, username, isLoggedIn, setSession, logout, clear };
});
