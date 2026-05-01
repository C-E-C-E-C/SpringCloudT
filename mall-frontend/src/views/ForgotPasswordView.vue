<template>
  <div class="forgot-page">
    <header class="header container">
      <router-link class="logo" to="/">🍰 甜谧时分</router-link>
    </header>

    <main class="center">
      <section class="panel card">
        <h1>找回密码</h1>
        <p>请输入您的注册邮箱，我们将发送验证码帮助您重置密码。</p>
        <form @submit.prevent="submit">
          <label>
            注册邮箱
            <input v-model="form.email" placeholder="请输入邮箱地址" />
          </label>
          <label>
            验证码
            <div class="row">
              <input v-model="form.code" placeholder="6位数字" />
              <button type="button">发送验证码</button>
            </div>
          </label>
          <label>
            新密码
            <input v-model="form.newPassword" placeholder="设置8-16位强密码" type="password" />
          </label>
          <button class="submit" type="submit">重置密码并登录</button>
        </form>
        <router-link class="back" to="/login">← 返回登录页面</router-link>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const form = reactive({ email: '', code: '', newPassword: '' });

const submit = () => {
  router.push('/login');
};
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

.back {
  display: block;
  text-align: center;
  margin-top: 12px;
  color: #9f9f9f;
  font-size: 12px;
}
</style>
