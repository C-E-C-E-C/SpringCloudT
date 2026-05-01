<template>
  <div class="register-page">
    <div class="register-card">
      <section class="illustration">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <h2>加入我们，<br />开启甜蜜之旅</h2>
        <p>注册成为会员，享受专属优惠、积分好礼和更多甜蜜惊喜。</p>
      </section>
      <section class="form-side">
        <div class="head">
          <h1>注册</h1>
          <p>已有账号？<router-link to="/login">立即登录</router-link></p>
        </div>
        <form class="form" @submit.prevent="registerSubmit">
          <label>
            用户名
            <input v-model="form.username" placeholder="请输入用户名（4-16个字符）" />
          </label>
          <label>
            邮箱地址
            <input v-model="form.email" placeholder="请输入邮箱地址" />
          </label>
          <label>
            验证码
            <div class="code-input">
              <input v-model="form.code" placeholder="请输入验证码" />
              <button type="button" class="code-btn" @click="sendCode" :disabled="codeSent">
                {{ codeSent ? `${countdown}秒后重试` : '获取验证码' }}
              </button>
            </div>
          </label>
          <label>
            设置密码
            <input v-model="form.password" placeholder="请设置密码（6-20个字符）" type="password" />
          </label>
          <label>
            确认密码
            <input v-model="form.confirmPassword" placeholder="请再次输入密码" type="password" />
          </label>
          <div class="row">
            <label><input v-model="form.agree" type="checkbox" /> 我已阅读并同意</label>
            <a href="#">《用户协议》</a>
          </div>
          <button class="submit" type="submit" @click="registerSubmit">立即注册</button>
        </form>
        <div class="social">
          <span>第三方快速注册</span>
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
import { useRouter } from 'vue-router';
import { toastError, toastSuccess, toastWarning } from '../utils/feedback';

const router = useRouter();
const codeSent = ref(false);
const countdown = ref(60);

const form = reactive({
  username: '',
  email: '',
  code: '',
  password: '',
  confirmPassword: '',
  agree: false
});

const sendCode = async () => {
  if (!form.email) {
    toastWarning('请先输入邮箱地址');
    return;
  }
  
  // 验证邮箱格式
  if (!form.email.match(/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/)) {
    toastWarning('请输入正确的邮箱地址');
    return;
  }

  try {
    const { userApi } = await import('../api');
    await userApi.sendEmailCode({ email: form.email });
    toastSuccess('验证码已发送，请查收邮件');
    codeSent.value = true;
    const timer = setInterval(() => {
      countdown.value--;
      if (countdown.value <= 0) {
        clearInterval(timer);
        codeSent.value = false;
        countdown.value = 60;
      }
    }, 1000);
  } catch (e) {
    toastError((e as Error).message || '发送失败，请稍后再试');
  }
};

const registerSubmit = async () => {
  // 表单验证
  if (!form.username || form.username.length < 4 || form.username.length > 16) {
    toastWarning('用户名长度应为4-16个字符');
    return;
  }
  if (!form.email || !form.email.match(/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/)) {
    toastWarning('请输入正确的邮箱地址');
    return;
  }
  if (!form.code) {
    toastWarning('请输入验证码');
    return;
  }
  if (!form.password || form.password.length < 6 || form.password.length > 20) {
    toastWarning('密码长度应为6-20个字符');
    return;
  }
  if (form.password !== form.confirmPassword) {
    toastWarning('两次输入的密码不一致');
    return;
  }
  if (!form.agree) {
    toastWarning('请先阅读并同意用户协议');
    return;
  }

  try {
    const { userApi } = await import('../api');
    await userApi.register({
      username: form.username,
      email: form.email,
      password: form.password,
      code: form.code
    });
    toastSuccess('注册成功！请登录');
    router.push('/login');
  } catch (e) {
    toastError((e as Error).message || '注册失败');
  }
};
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
}

.register-card {
  width: min(1080px, 100%);
  min-height: 700px;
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

.code-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
}

.code-input input {
  width: 100%;
}

.code-btn {
  border: 0;
  border-radius: 16px;
  background: var(--pink-main);
  color: #fff;
  padding: 0 20px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
}

.code-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #999;
}

.row a {
  color: var(--pink-strong);
  font-weight: 700;
}

.submit {
  border: 0;
  border-radius: 16px;
  background: var(--pink-main);
  color: #fff;
  padding: 14px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 8px;
}

.submit:hover {
  background: var(--pink-strong);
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
  .register-card {
    grid-template-columns: 1fr;
  }
}
</style>
