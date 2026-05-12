<template>
  <view class="page">
    <view class="card form">
      <text class="title">注册</text>
      <up-form label-position="top">
        <up-form-item label="用户名">
          <up-input v-model="username" border="surround" placeholder="用户名" />
        </up-form-item>
        <up-form-item label="邮箱">
          <up-input v-model="email" border="surround" placeholder="邮箱" />
        </up-form-item>
        <up-form-item label="验证码">
          <up-input v-model="code" border="surround" placeholder="邮箱验证码" />
        </up-form-item>
        <up-form-item label="密码">
          <up-input v-model="password" type="password" border="surround" placeholder="密码" />
        </up-form-item>
      </up-form>
      <up-button type="primary" shape="circle" text="发送验证码" plain class="mb" @click="sendCode" />
      <up-button type="primary" shape="circle" text="注册" :loading="loading" @click="submit" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { register as registerUser, sendEmailCode } from "@/services/auth.service";

const username = ref("");
const email = ref("");
const code = ref("");
const password = ref("");
const loading = ref(false);

async function sendCode() {
  if (!email.value.trim()) {
    uni.showToast({ title: "请填写邮箱", icon: "none" });
    return;
  }
  try {
    await sendEmailCode(email.value.trim());
    uni.showToast({ title: "已发送", icon: "none" });
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "发送失败", icon: "none" });
  }
}

async function submit() {
  if (!username.value.trim() || !password.value || !email.value.trim() || !code.value.trim()) {
    uni.showToast({ title: "请填写完整", icon: "none" });
    return;
  }
  loading.value = true;
  try {
    await registerUser({
      username: username.value.trim(),
      password: password.value,
      email: email.value.trim(),
      code: code.value.trim(),
    });
    uni.showToast({ title: "注册成功", icon: "success" });
    setTimeout(() => {
      uni.navigateBack();
    }, 500);
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "注册失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 32rpx 24rpx;
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 40rpx 32rpx;
}
.title {
  font-size: 40rpx;
  font-weight: 800;
  color: #ffb6c1;
  margin-bottom: 32rpx;
  display: block;
}
.mb {
  margin-bottom: 20rpx;
}
</style>
