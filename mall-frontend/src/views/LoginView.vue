<template>
  <div class="login-page">
    <div class="login-card">
      <section class="illustration">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <h2>欢迎回来，<br />我们的甜蜜收藏家</h2>
        <p>每一天都值得被一份甜点治愈。登录即刻享受您的专属会员权益。</p>
      </section>
      <section class="form-side">
        <div class="head">
          <h1>登录</h1>
          <p>没有账号？<router-link to="/register">立即注册</router-link></p>
        </div>
        <form class="form" @submit.prevent="loginSubmit">
          <label>
            手机号码 / 邮箱
            <input v-model="form.username" placeholder="请输入您的账号" />
          </label>
          <label>
            登录密码
            <input v-model="form.password" placeholder="请输入密码" type="password" />
          </label>
          <div class="row">
            <label><input type="checkbox" /> 记住登录状态</label>
            <router-link to="/forgot-password">忘记密码？</router-link>
          </div>
          <button class="submit" type="submit" :disabled="submitting">
            {{ submitting ? '登录中…' : '开启甜蜜之旅' }}
          </button>
        </form>
        <div class="social">
          <span>第三方快速登录</span>
          <div class="icons">
            <button>微信</button>
            <button>微博</button>
            <button>QQ</button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { userApi } from '../api';
import { toastError, toastSuccess, toastWarning } from '../utils/feedback';

const router = useRouter();
const route = useRoute();
const form = reactive({ username: '', password: '' });
const auth = useAuthStore();
const submitting = ref(false);

const loginSubmit = async () => {
  if (!form.username.trim()) {
    toastWarning('请输入账号');
    return;
  }
  if (!form.password) {
    toastWarning('请输入密码');
    return;
  }
  submitting.value = true;
  try {
    const data = await userApi.login({ username: form.username.trim(), password: form.password });
    auth.setSession(data.token, data.userId, data.username, data.nickname || data.username);
    toastSuccess('登录成功');
    const redirect = (route.query.redirect as string) || '/';
    await router.push(redirect);
  } catch (e) {
    toastError((e as Error).message || '登录失败');
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
}

.login-card {
  width: min(1080px, 100%);
  min-height: 650px;
  background: #fff;
  border-radius: 40px;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1fr 1fr;
  box-shadow: 0 24px 58px rgba(0, 0, 0, 0.08);
}

.illustration {
  background: var(--yellow-soft);
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.logo {
  font-size: 32px;
  font-weight: 800;
  color: var(--pink-strong);
  margin-bottom: 30px;
}

.illustration h2 {
  font-size: 44px;
  line-height: 1.2;
  margin: 0;
}

.illustration p {
  color: #777;
}

.form-side {
  padding: 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 26px;
}

.head h1 {
  margin: 0;
}

.head p,
.head a {
  color: #9a9a9a;
  font-size: 13px;
}

.head a {
  color: var(--pink-strong);
  font-weight: 700;
}

.form {
  display: grid;
  gap: 14px;
}

.form label {
  display: grid;
  gap: 8px;
  color: #777;
  font-size: 13px;
}

.form input {
  border: 0;
  border-radius: 16px;
  background: #f8f8f8;
  padding: 14px;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #999;
}

.submit {
  border: 0;
  border-radius: 16px;
  background: var(--pink-main);
  color: #fff;
  padding: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: opacity 0.2s ease, transform 0.15s ease;
}

.submit:hover:not(:disabled) {
  opacity: 0.92;
  transform: translateY(-1px);
}

.submit:disabled {
  opacity: 0.65;
  cursor: not-allowed;
  transform: none;
}

.social {
  margin-top: 18px;
  text-align: center;
  color: #bbb;
}

.icons {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 10px;
}

.icons button {
  border: 0;
  border-radius: 12px;
  padding: 12px;
  background: #f6f6f6;
}

@media (max-width: 900px) {
  .login-card {
    grid-template-columns: 1fr;
  }
}
</style>
