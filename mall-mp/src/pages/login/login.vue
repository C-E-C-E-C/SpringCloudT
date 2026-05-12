<template>
  <view class="page">
    <view class="card form">
      <text class="title">登录</text>
      <up-form label-position="top">
        <up-form-item label="用户名">
          <up-input v-model="username" border="surround" placeholder="请输入用户名" />
        </up-form-item>
        <up-form-item label="密码">
          <up-input v-model="password" type="password" border="surround" placeholder="请输入密码" />
        </up-form-item>
      </up-form>
      <up-button type="primary" shape="circle" text="登录" :loading="loading" @click="submit" />
      <view class="links">
        <text class="link" @click="goRegister">注册</text>
        <text class="link" @click="goForgot">忘记密码</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { onLoad } from "@dcloudio/uni-app";
import { userApi } from "@/api";
import { useAuthStore } from "@/store/auth";
import { useCartStore } from "@/store/cart";

const username = ref("");
const password = ref("");
const loading = ref(false);
const redirect = ref("");

const auth = useAuthStore();
const cart = useCartStore();

onLoad((q) => {
  const r = q?.redirect;
  if (typeof r === "string" && r) {
    redirect.value = decodeURIComponent(r);
  }
});

async function submit() {
  if (!username.value.trim() || !password.value) {
    uni.showToast({ title: "请填写用户名和密码", icon: "none" });
    return;
  }
  loading.value = true;
  try {
    const res = await userApi.login({
      username: username.value.trim(),
      password: password.value,
    });
    auth.setSession(res.token, res.userId, res.username, res.nickname);
    try {
      await cart.mergeGuestCartToServer();
    } catch {
      /* 购物车同步失败不阻断登录，用户可在购物车页下拉重试 */
    }
    uni.showToast({ title: "登录成功", icon: "success" });
    setTimeout(() => {
      const r = redirect.value;
      if (!r) {
        uni.switchTab({ url: "/pages/user-center/user-center" });
        return;
      }
      const path = r.split("?")[0];
      if (
        path === "/pages/home/home" ||
        path === "/pages/category/category" ||
        path === "/pages/cart/cart" ||
        path === "/pages/user-center/user-center"
      ) {
        uni.switchTab({ url: path });
        return;
      }
      uni.redirectTo({ url: r });
    }, 400);
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "登录失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}

function goRegister() {
  uni.navigateTo({ url: "/pages/register/register" });
}

function goForgot() {
  uni.navigateTo({ url: "/pages/forgot-password/forgot-password" });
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
.links {
  display: flex;
  justify-content: space-between;
  margin-top: 24rpx;
}
.link {
  font-size: 26rpx;
  color: #ffb6c1;
}
</style>
