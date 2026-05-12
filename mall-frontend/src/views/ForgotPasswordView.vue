<template>
  <div class="forgot-page">
    <header class="header container">
      <router-link class="logo" to="/">🍰 甜谧时分</router-link>
    </header>

    <main class="center">
      <section class="panel card">
        <h1>找回密码</h1>
        <p>请输入注册邮箱，我们将发送验证码，验证通过后即可设置新密码。</p>
        <form @submit.prevent="submit">
          <label>
            注册邮箱
            <input v-model="form.email" type="email" placeholder="请输入邮箱地址" autocomplete="email" />
          </label>
          <label>
            验证码
            <div class="row">
              <input v-model="form.code" placeholder="6 位数字" maxlength="6" />
              <button type="button" :disabled="cooldown > 0" @click="sendCode">
                {{ cooldown > 0 ? `${cooldown}s 后重发` : '发送验证码' }}
              </button>
            </div>
          </label>
          <label>
            新密码
            <input v-model="form.newPassword" placeholder="6-20 位字符" type="password" autocomplete="new-password" />
          </label>
          <label>
            确认新密码
            <input v-model="form.confirmPassword" placeholder="再次输入新密码" type="password" autocomplete="new-password" />
          </label>
          <button class="submit" type="submit" :disabled="loading">{{ loading ? '提交中…' : '重置密码' }}</button>
        </form>
        <router-link class="back" to="/login">← 返回登录页面</router-link>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { userApi } from '@/api/userApi';

const router = useRouter();
const form = reactive({ email: '', code: '', newPassword: '', confirmPassword: '' });
const loading = ref(false);
const cooldown = ref(0);
let timer: ReturnType<typeof setInterval> | null = null;

function clearTimer() {
  if (timer != null) {
    clearInterval(timer);
    timer = null;
  }
}

function startCooldown(seconds: number) {
  clearTimer();
  cooldown.value = seconds;
  timer = setInterval(() => {
    cooldown.value -= 1;
    if (cooldown.value <= 0) {
      clearTimer();
      cooldown.value = 0;
    }
  }, 1000);
}

onUnmounted(() => clearTimer());

async function sendCode() {
  const email = form.email.trim();
  if (!email) {
    alert('请填写邮箱');
    return;
  }
  try {
    await userApi.sendEmailCode({ email });
    startCooldown(60);
    alert('验证码已发送，请查收邮件');
  } catch (e) {
    alert(e instanceof Error ? e.message : '发送失败');
  }
}

async function submit() {
  const email = form.email.trim();
  const code = form.code.trim();
  const newPassword = form.newPassword;
  const confirmPassword = form.confirmPassword;
  if (!email || !code || !newPassword || !confirmPassword) {
    alert('请填写完整');
    return;
  }
  if (newPassword.length < 6 || newPassword.length > 20) {
    alert('密码长度为 6-20 位');
    return;
  }
  if (newPassword !== confirmPassword) {
    alert('两次密码不一致');
    return;
  }
  loading.value = true;
  try {
    await userApi.resetPassword({ email, code, newPassword });
    alert('密码已重置，请使用新密码登录');
    router.push('/login');
  } catch (e) {
    alert(e instanceof Error ? e.message : '重置失败');
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.forgot-page {
  min-height: 100vh;
}

.header {
  padding-top: 46px;
}

.logo {
  font-size: 32px;
  font-weight: 800;
  color: var(--pink-strong);
}

.center {
  min-height: calc(100vh - 120px);
  display: grid;
  place-items: center;
  padding: 20px;
}

.panel {
  width: min(520px, 100%);
  padding: 28px;
  border-radius: 38px;
  box-shadow: 0 14px 34px rgba(255, 209, 220, 0.23);
}

h1 {
  margin: 0;
}

p {
  color: #9a9a9a;
  font-size: 14px;
}

form {
  margin-top: 12px;
  display: grid;
  gap: 12px;
}

label {
  display: grid;
  gap: 8px;
  font-size: 12px;
  color: #8f8f8f;
  font-weight: 700;
}

input {
  border: 0;
  border-radius: 15px;
  background: #f8f8f8;
  padding: 14px;
}

.row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
}

.row button {
  border: 0;
  border-radius: 15px;
  padding: 0 14px;
  background: var(--yellow-soft);
  color: var(--pink-strong);
  font-weight: 700;
  white-space: nowrap;
}

.row button:disabled {
  opacity: 0.6;
}

.submit {
  margin-top: 6px;
  border: 0;
  border-radius: 16px;
  background: var(--pink-main);
  color: #fff;
  padding: 16px;
  font-weight: 700;
}

.submit:disabled {
  opacity: 0.7;
}

.back {
  display: block;
  text-align: center;
  margin-top: 12px;
  color: #9f9f9f;
  font-size: 12px;
}
</style>
