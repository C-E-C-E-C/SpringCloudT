<template>
  <view class="page">
    <view v-if="store.isEmpty" class="empty-wrap">
      <up-empty mode="car" text="购物车是空的" />
      <view class="empty-btn">
        <up-button type="primary" shape="circle" text="去逛逛" @click="goHome" />
      </view>
    </view>
    <view v-else class="list">
      <view v-for="it in store.items" :key="it.id" class="row card">
        <image class="thumb" mode="aspectFill" :src="it.image" />
        <view class="meta">
          <text class="title">{{ it.title }}</text>
          <text v-if="it.spec" class="spec">{{ it.spec }}</text>
          <view class="bottom">
            <text class="price">¥{{ it.price.toFixed(2) }}</text>
            <view class="step">
              <up-button size="mini" text="-" @click="dec(it.id)" />
              <text class="num">{{ it.quantity }}</text>
              <up-button size="mini" text="+" @click="inc(it.id)" />
            </view>
          </view>
        </view>
      </view>
      <view class="bar">
        <text class="total">合计 ¥{{ total.toFixed(2) }}</text>
        <up-button type="primary" shape="circle" text="去结算" @click="checkout" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { onShow } from "@dcloudio/uni-app";
import { getToken } from "@/api";
import { useCartStore } from "@/store/cart";

const store = useCartStore();
const total = computed(() => store.totalAmount);

onShow(() => {
  if (getToken()) {
    void store.refreshFromServer().catch(() => {
      uni.showToast({ title: "购物车同步失败", icon: "none" });
    });
  }
});

async function inc(id: number) {
  const it = store.items.find((x) => x.id === id);
  if (!it) return;
  try {
    await store.addToCartItem({
      id: it.id,
      title: it.title,
      price: it.price,
      image: it.image,
      quantity: 1,
      spec: it.spec,
    });
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "更新失败", icon: "none" });
  }
}

async function dec(id: number) {
  try {
    await store.decrement(id);
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "更新失败", icon: "none" });
  }
}

function goHome() {
  uni.switchTab({ url: "/pages/home/home" });
}

function checkout() {
  if (!getToken()) {
    uni.navigateTo({ url: "/pages/login/login?redirect=/pages/checkout/checkout" });
    return;
  }
  uni.navigateTo({ url: "/pages/checkout/checkout" });
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  padding-bottom: 200rpx;
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
}
.empty-wrap {
  padding-top: 120rpx;
}
.empty-btn {
  display: flex;
  justify-content: center;
  margin-top: 32rpx;
}
.list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}
.row {
  display: flex;
  gap: 20rpx;
  padding: 20rpx;
}
.thumb {
  width: 180rpx;
  height: 180rpx;
  border-radius: 16rpx;
  background: #f5f5f5;
}
.meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.title {
  font-size: 28rpx;
  font-weight: 700;
  color: #4a4a4a;
}
.spec {
  font-size: 22rpx;
  color: #888;
}
.bottom {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  font-size: 30rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.step {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.num {
  min-width: 48rpx;
  text-align: center;
  font-size: 28rpx;
}
.bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 24rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
  background: rgba(255, 254, 248, 0.96);
  border-top: 1rpx solid rgba(255, 209, 220, 0.3);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.total {
  font-size: 30rpx;
  font-weight: 800;
  color: #4a4a4a;
}
</style>
