<template>
  <view class="page">
    <view v-if="!auth.isLoggedIn" class="card hint-card">
      <text class="h2">我的订单</text>
      <text class="p">请先登录后查看订单</text>
      <up-button type="primary" shape="circle" text="去登录" @click="goLogin" />
    </view>

    <view v-else>
      <view v-if="loading && orders.length === 0" class="card">
        <text class="p">加载中…</text>
      </view>
      <view v-else-if="loadError" class="card">
        <text class="err">{{ loadError }}</text>
        <up-button type="primary" shape="circle" plain text="重试" class="retry" @click="loadOrders" />
      </view>
      <view v-else-if="orders.length === 0" class="card">
        <text class="h2">我的订单</text>
        <up-empty mode="order" text="暂无订单" />
      </view>
      <view v-else class="list">
        <view v-for="o in orders" :key="o.id" class="card order-card">
          <view class="row top">
            <text class="no">{{ o.orderNo || "—" }}</text>
            <text class="status">{{ statusText(o.status) }}</text>
          </view>
          <view class="row mid">
            <text class="label">收货人</text>
            <text class="val">{{ o.receiver || "—" }} {{ o.phone || "" }}</text>
          </view>
          <view class="row mid">
            <text class="label">地址</text>
            <text class="val addr">{{ o.address || "—" }}</text>
          </view>
          <view class="row bottom">
            <text class="time">{{ o.createTime || "" }}</text>
            <text class="amt">{{ fmtMoney(o.payAmount ?? o.totalAmount) }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { onPullDownRefresh, onShow } from "@dcloudio/uni-app";
import { orderService } from "@/services/order.service";
import type { OrderApi } from "@/types";
import { useAuthStore } from "@/store/auth";

const auth = useAuthStore();
const loading = ref(false);
const loadError = ref("");
const orders = ref<OrderApi[]>([]);

function statusText(s?: number) {
  const m: Record<number, string> = {
    0: "待支付",
    1: "待发货",
    2: "待收货",
    3: "已完成",
    4: "已关闭",
  };
  if (s === undefined || s === null) return "未知";
  return m[s] ?? `状态${s}`;
}

function fmtMoney(v: number | string | undefined) {
  if (v === undefined || v === null) return "—";
  const n = typeof v === "string" ? parseFloat(v) : v;
  if (Number.isNaN(n)) return String(v);
  return `¥${n.toFixed(2)}`;
}

function goLogin() {
  uni.navigateTo({
    url: `/pages/login/login?redirect=${encodeURIComponent("/pages/my-orders/my-orders")}`,
  });
}

async function loadOrders() {
  if (!auth.isLoggedIn) {
    orders.value = [];
    return;
  }
  loading.value = true;
  loadError.value = "";
  try {
    const p = await orderService.page({ pageNum: 1, pageSize: 50 });
    orders.value = p.records || [];
  } catch (e) {
    loadError.value = e instanceof Error ? e.message : "加载失败";
    orders.value = [];
  } finally {
    loading.value = false;
    uni.stopPullDownRefresh();
  }
}

onShow(() => {
  void loadOrders();
});

onPullDownRefresh(() => {
  void loadOrders();
});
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
  padding: 32rpx;
}
.h2 {
  font-size: 34rpx;
  font-weight: 800;
  color: #ffb6c1;
  display: block;
  margin-bottom: 16rpx;
}
.p {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 24rpx;
  display: block;
}
.hint-card .p {
  margin-bottom: 32rpx;
}
.list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.order-card {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}
.row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}
.row.top {
  border-bottom: 1rpx solid rgba(255, 209, 220, 0.25);
  padding-bottom: 16rpx;
  margin-bottom: 8rpx;
}
.no {
  font-size: 26rpx;
  color: #333;
  font-weight: 600;
}
.status {
  font-size: 24rpx;
  color: #ffb6c1;
  flex-shrink: 0;
}
.mid .label {
  font-size: 24rpx;
  color: #999;
  width: 120rpx;
  flex-shrink: 0;
}
.mid .val {
  font-size: 26rpx;
  color: #444;
  flex: 1;
  text-align: right;
}
.addr {
  word-break: break-all;
}
.row.bottom {
  margin-top: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid rgba(255, 209, 220, 0.2);
}
.time {
  font-size: 22rpx;
  color: #999;
}
.amt {
  font-size: 30rpx;
  font-weight: 700;
  color: #ff8da1;
}
.err {
  font-size: 26rpx;
  color: #e54d42;
  display: block;
  margin-bottom: 24rpx;
}
.retry {
  margin-top: 8rpx;
}
</style>
