<template>
  <view class="page">
    <view v-if="!getToken()" class="card">
      <text class="p">请先登录后再结算。</text>
      <up-button type="primary" shape="circle" text="去登录" @click="goLogin" />
    </view>

    <view v-else-if="store.isEmpty" class="card empty-cart">
      <text class="p">购物车是空的，请先选购商品。</text>
      <up-button type="primary" shape="circle" text="去逛逛" @click="goHome" />
    </view>

    <view v-else class="main">
      <view class="card block">
        <view class="head">
          <text class="h2">收货地址</text>
          <text class="link" @click="goAddress">管理地址</text>
        </view>
        <view v-if="addrLoading" class="muted">加载地址中…</view>
        <view v-else-if="selectedAddress" class="addr-box" @click="goAddress">
          <text class="strong">{{ selectedAddress.receiver }} {{ maskPhone(selectedAddress.phone) }}</text>
          <text class="addr-txt">{{ fullAddressLine(selectedAddress) }}</text>
        </view>
        <view v-else class="addr-empty">
          <text class="p">暂无可用收货地址</text>
          <up-button type="primary" shape="circle" plain text="去添加" @click="goAddress" />
        </view>
      </view>

      <view class="card block">
        <text class="h2">商品清单</text>
        <view v-for="it in store.items" :key="it.id" class="row line-item">
          <image class="thumb" mode="aspectFill" :src="it.image" />
          <view class="meta">
            <text class="t">{{ it.title }}</text>
            <text v-if="it.spec" class="spec">{{ it.spec }}</text>
          </view>
          <view class="amt">
            <text class="price">¥{{ it.price.toFixed(2) }}</text>
            <text class="qty">× {{ it.quantity }}</text>
          </view>
        </view>
      </view>

      <view class="card sum">
        <text>商品小计</text>
        <text class="sub">¥{{ goodsSubtotal.toFixed(2) }}</text>
      </view>
      <view class="card sum">
        <text>实付金额</text>
        <text class="pay">¥{{ payAmount.toFixed(2) }}</text>
      </view>

      <text v-if="submitError" class="err">{{ submitError }}</text>

      <up-button
        type="primary"
        shape="circle"
        text="提交订单"
        :loading="submitting"
        :disabled="!selectedAddress || submitting"
        @click="submitOrder"
      />
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onLoad, onShow } from "@dcloudio/uni-app";
import { getToken } from "@/api";
import { resolveCheckoutAddress } from "@/services/address.service";
import { submitOrderFromCart } from "@/services/order.service";
import type { UserAddressApi } from "@/types";
import { useAuthStore } from "@/store/auth";
import { useCartStore } from "@/store/cart";

const auth = useAuthStore();
const store = useCartStore();

const addrLoading = ref(false);
const selectedAddress = ref<UserAddressApi | null>(null);
const submitting = ref(false);
const submitError = ref("");
/** 从地址页带 query 进入时选用 */
const queryAddressId = ref<number | null>(null);

const goodsSubtotal = computed(() => store.items.reduce((s, i) => s + i.price * i.quantity, 0));
const payAmount = computed(() => goodsSubtotal.value);

function goLogin() {
  uni.navigateTo({
    url: "/pages/login/login?redirect=" + encodeURIComponent("/pages/checkout/checkout"),
  });
}

function goHome() {
  uni.switchTab({ url: "/pages/home/home" });
}

function goAddress() {
  uni.navigateTo({ url: "/pages/address-manage/address-manage" });
}

function maskPhone(phone: string) {
  if (phone && phone.length >= 11) {
    return phone.slice(0, 3) + "****" + phone.slice(-4);
  }
  return phone;
}

function fullAddressLine(a: UserAddressApi) {
  return [a.province, a.city, a.area, a.detail].filter(Boolean).join(" ").replace(/\s+/g, " ");
}

async function resolveAddress(uid: number) {
  selectedAddress.value = await resolveCheckoutAddress(uid, queryAddressId.value);
}

async function loadAddress() {
  if (!getToken() || auth.userId == null) {
    selectedAddress.value = null;
    return;
  }
  addrLoading.value = true;
  submitError.value = "";
  try {
    await resolveAddress(auth.userId);
  } catch (e) {
    submitError.value = e instanceof Error ? e.message : "加载地址失败";
    selectedAddress.value = null;
  } finally {
    addrLoading.value = false;
  }
}

onLoad((q) => {
  const raw = q?.addressId;
  const n = parseInt(String(Array.isArray(raw) ? raw[0] : raw || ""), 10);
  queryAddressId.value = Number.isNaN(n) ? null : n;
});

onShow(() => {
  if (!getToken()) return;
  void store.refreshFromServer().catch(() => {});
  void loadAddress();
});

async function submitOrder() {
  const uid = auth.userId;
  if (uid == null) {
    goLogin();
    return;
  }
  const addr = selectedAddress.value;
  if (addr == null) {
    uni.showToast({ title: "请添加收货地址", icon: "none" });
    return;
  }
  if (store.isEmpty) {
    uni.showToast({ title: "购物车为空", icon: "none" });
    return;
  }
  submitting.value = true;
  submitError.value = "";
  try {
    await submitOrderFromCart({
      userId: uid,
      address: addr,
      items: [...store.items],
    });
    await store.clear();
    uni.showToast({ title: "订单提交成功", icon: "success" });
    setTimeout(() => {
      uni.redirectTo({ url: "/pages/my-orders/my-orders" });
    }, 600);
  } catch (e) {
    const m = e instanceof Error ? e.message : "提交失败";
    submitError.value = m;
    uni.showToast({ title: m, icon: "none" });
  } finally {
    submitting.value = false;
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 28rpx;
  margin-bottom: 20rpx;
}
.p {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 24rpx;
  display: block;
}
.empty-cart .p {
  margin-bottom: 32rpx;
}
.main > .up-button {
  margin-top: 8rpx;
}
.block .h2 {
  font-size: 30rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.link {
  font-size: 26rpx;
  color: #ffb6c1;
}
.muted {
  font-size: 26rpx;
  color: #999;
}
.addr-box {
  padding: 16rpx 0;
}
.strong {
  font-size: 28rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 12rpx;
}
.addr-txt {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}
.addr-empty {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 20rpx;
}
.line-item {
  display: flex;
  gap: 20rpx;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid rgba(255, 209, 220, 0.2);
}
.line-item:last-child {
  border-bottom: 0;
}
.thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}
.meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.t {
  font-size: 28rpx;
  font-weight: 600;
  color: #4a4a4a;
}
.spec {
  font-size: 22rpx;
  color: #888;
}
.amt {
  text-align: right;
  flex-shrink: 0;
}
.price {
  font-size: 28rpx;
  font-weight: 700;
  color: #ffb6c1;
  display: block;
}
.qty {
  font-size: 24rpx;
  color: #999;
}
.sum {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 28rpx;
}
.sub {
  color: #666;
}
.pay {
  font-weight: 800;
  font-size: 32rpx;
  color: #ffb6c1;
}
.err {
  display: block;
  font-size: 26rpx;
  color: #e54d42;
  margin-bottom: 16rpx;
  padding: 0 8rpx;
}
</style>
