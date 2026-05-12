<template>
  <view class="page">
    <view class="header card">
      <text class="brand">🍰 甜谧时分</text>
      <text v-if="auth.isLoggedIn" class="nick">{{ auth.nickname || auth.username }}</text>
      <text v-else class="hint">登录后享受完整服务</text>
      <up-button
        v-if="!auth.isLoggedIn"
        type="primary"
        shape="circle"
        text="登录 / 注册"
        @click="goLogin"
      />
      <up-button v-else plain shape="circle" text="退出登录" @click="onLogout" />
    </view>

    <view class="cells card">
      <view class="cell" @click="needLogin('/pages/my-orders/my-orders')">
        <text>我的订单</text>
        <text class="arrow">›</text>
      </view>
      <view class="cell" @click="needLogin('/pages/address-manage/address-manage')">
        <text>地址管理</text>
        <text class="arrow">›</text>
      </view>
      <view class="cell" @click="go('/pages/coupon-center/coupon-center')">
        <text>领券中心</text>
        <text class="arrow">›</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { getToken } from "@/api";
import { useAuthStore } from "@/store/auth";
import { useCartStore } from "@/store/cart";

const auth = useAuthStore();
const cart = useCartStore();

function goLogin() {
  uni.navigateTo({ url: "/pages/login/login" });
}

function go(url: string) {
  uni.navigateTo({ url });
}

function needLogin(url: string) {
  if (!getToken()) {
    uni.navigateTo({ url: `/pages/login/login?redirect=${encodeURIComponent(url)}` });
    return;
  }
  uni.navigateTo({ url });
}

async function onLogout() {
  await auth.logout();
  cart.clearLocal();
  uni.showToast({ title: "已退出", icon: "none" });
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
}
.header {
  padding: 40rpx 32rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  align-items: flex-start;
}
.brand {
  font-size: 40rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.nick {
  font-size: 32rpx;
  color: #4a4a4a;
}
.hint {
  font-size: 26rpx;
  color: #888;
}
.cells {
  margin-top: 24rpx;
  overflow: hidden;
}
.cell {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx;
  border-bottom: 1rpx solid rgba(255, 209, 220, 0.2);
  font-size: 28rpx;
  color: #4a4a4a;
}
.cell:last-child {
  border-bottom: 0;
}
.arrow {
  color: #ffb6c1;
  font-size: 36rpx;
}
</style>
