<template>
  <div class="page-orders">
    <header class="top-nav">
      <div class="container nav-inner">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <div class="right-links">
          <router-link to="/">首页</router-link>
          <router-link to="/checkout">🛒</router-link>
          <router-link to="/user-center">👤</router-link>
        </div>
      </div>
    </header>

    <main class="container body">
      <aside class="sidebar">
        <div class="profile card">
          <div class="name">苏小小</div>
          <small>甜度等级：V3</small>
          <div class="stats">
            <div><strong>12</strong><span>积分</span></div>
            <div><strong>3</strong><span>卡券</span></div>
            <div><strong>248</strong><span>余额</span></div>
          </div>
        </div>
        <nav class="menu card">
          <router-link to="/user-center">个人概览</router-link>
          <router-link to="/my-orders" class="active">我的订单</router-link>
          <router-link to="/coupon-center">优惠券包</router-link>
          <router-link to="/my-favorites">我的收藏</router-link>
          <router-link to="/address-manage">地址管理</router-link>
          <a href="#">客服中心</a>
          <a href="#">账号设置</a>
        </nav>
      </aside>

      <section class="main">
        <div class="card">
          <div class="tabs">
            <button 
              v-for="tab in tabs" 
              :key="tab.value"
              :class="{ active: activeTab === tab.value }"
              @click="activeTab = tab.value"
            >
              {{ tab.label }}
            </button>
          </div>
        </div>

        <div class="order-list" v-if="filteredOrders.length > 0">
          <div v-for="order in filteredOrders" :key="order.id" class="order-card">
            <div class="order-header">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-time">{{ order.createTime }}</span>
              <span class="order-status" :class="'status-' + order.status">
                {{ getStatusText(order.status) }}
              </span>
            </div>
            <div class="order-body-line">
              <p>金额合计：<strong>¥{{ order.payAmount ?? order.totalPrice }}</strong></p>
              <p class="addr">收货人：{{ order.receiver }} {{ order.phone }} · {{ order.address }}</p>
            </div>
            <ul v-if="(orderItemMap[order.id] || []).length" class="order-item-lines">
              <li v-for="it in orderItemMap[order.id]" :key="it.id ?? it.productName">
                <img
                  v-if="it.productImage"
                  :src="it.productImage"
                  class="it-img"
                  alt=""
                />
                <div class="it-main">
                  <span class="it-name">{{ it.productName }}</span>
                  <span class="it-sub">x{{ it.quantity }} · ¥{{ lineItemSubtotal(it) }}</span>
                </div>
              </li>
            </ul>
            <div class="order-footer">
              <div class="total">
                订单号 {{ order.orderNo }} ·
                <strong>¥{{ order.totalPrice }}</strong>
              </div>
              <div class="actions">
                <button v-if="order.status === 0" class="btn primary" @click="payOrder(order.id)">立即付款</button>
                <button v-if="order.status === 2" class="btn primary" @click="confirmReceipt(order.id)">确认收货</button>
                <button v-if="order.status === 3" class="btn" @click="review(order.id)">评价</button>
                <button class="btn" @click="viewDetail(order.id)">查看详情</button>
                <button class="btn danger" @click="deleteOrder(order.id)">删除订单</button>
              </div>
            </div>
          </div>
        </div>

        <div class="empty" v-else>
          <div class="empty-icon">📦</div>
          <p>暂无订单</p>
          <router-link to="/" class="btn primary">去逛逛</router-link>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAuthStore } from '../stores/auth';
import { orderApi, orderItemApi } from '../api';
import type { OrderApi, OrderItemApi } from '../api/types';

type OrderRow = OrderApi & {
  id: number;
  createTime: string;
  orderNo: string;
  status: number;
  totalPrice: string;
  payAmount: string;
  receiver: string;
  phone: string;
  address: string;
};

const tabs = [
  { label: '全部订单', value: 'all' },
  { label: '待付款', value: '0' },
  { label: '待发货', value: '1' },
  { label: '待收货', value: '2' },
  { label: '已完成', value: '3' },
  { label: '已关闭', value: '4' }
];

const activeTab = ref('all');

const auth = useAuthStore();
const orders = ref<OrderRow[]>([]);
const orderItemMap = ref<Record<number, OrderItemApi[]>>({});

function fmtMoney(v: number | string) {
  const n = typeof v === 'string' ? parseFloat(v) : v;
  return Number.isNaN(n) ? '0.00' : n.toFixed(2);
}

function lineItemSubtotal(it: OrderItemApi) {
  if (it.totalPrice != null) {
    return fmtMoney(it.totalPrice);
  }
  const p = typeof it.price === 'string' ? parseFloat(it.price) : it.price;
  return fmtMoney(p * (it.quantity || 0));
}

async function loadOrderItemsForOrders(list: OrderRow[]) {
  if (list.length === 0) {
    orderItemMap.value = {};
    return;
  }
  const next: Record<number, OrderItemApi[]> = {};
  await Promise.all(
    list.map(async (o) => {
      const p = await orderItemApi.page({ pageNum: 1, pageSize: 200, orderId: o.id });
      next[o.id] = p.records || [];
    })
  );
  orderItemMap.value = next;
}

function mapOrderPageRow(o: OrderApi): OrderRow {
  return {
    ...o,
    id: o.id as number,
    status: o.status ?? 0,
    createTime: o.createTime != null ? String(o.createTime).replace('T', ' ').slice(0, 19) : '',
    orderNo: o.orderNo || '',
    totalPrice: fmtMoney(o.totalAmount ?? 0),
    payAmount: fmtMoney(o.payAmount ?? o.totalAmount ?? 0),
    receiver: o.receiver || '',
    phone: o.phone || '',
    address: o.address || ''
  };
}

onMounted(async () => {
  const uid = auth.userId;
  if (uid == null) {
    return;
  }
  const page = await orderApi.page({ pageNum: 1, pageSize: 50, userId: uid });
  const rows = (page.records || []).map(mapOrderPageRow);
  orders.value = rows;
  await loadOrderItemsForOrders(rows);
});

const filteredOrders = computed(() => {
  if (activeTab.value === 'all') {
    return orders.value;
  }
  return orders.value.filter(
    (order) => order.status === parseInt(activeTab.value, 10)
  );
});

const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已关闭'
  };
  return statusMap[status] || '未知';
};

const reloadOrders = async () => {
  const uid = auth.userId;
  if (uid == null) {
    return;
  }
  const page = await orderApi.page({ pageNum: 1, pageSize: 50, userId: uid });
  const rows = (page.records || []).map(mapOrderPageRow);
  orders.value = rows;
  await loadOrderItemsForOrders(rows);
};

const payOrder = async (id: number) => {
  const row = await orderApi.getById(id);
  if (row == null) {
    return;
  }
  if (row.status !== 0) {
    return;
  }
  await orderApi.update({
    ...row,
    id: row.id as number,
    status: 1,
    payType: row.payType ?? 1
  });
  await reloadOrders();
};

const confirmReceipt = async (id: number) => {
  const row = await orderApi.getById(id);
  if (row == null) {
    return;
  }
  if (row.status !== 2) {
    return;
  }
  await orderApi.update({ ...row, id: row.id as number, status: 3 });
  await reloadOrders();
};

const deleteOrder = async (id: number) => {
  const ok = window.confirm('确定删除该订单吗？删除后不可恢复。');
  if (!ok) {
    return;
  }
  await orderApi.delete(id);
  await reloadOrders();
};

const review = (id: number) => {
  console.log('评价订单', id);
};

const viewDetail = (id: number) => {
  console.log('查看订单详情', id);
};
</script>

<style scoped>
.top-nav {
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(255, 209, 220, 0.2);
}

.nav-inner {
  height: 80px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 30px;
  font-weight: 800;
  color: var(--pink-strong);
}

.right-links {
  display: flex;
  gap: 20px;
  align-items: center;
}

.body {
  margin-top: 26px;
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 20px;
}

.profile,
.menu {
  padding: 18px;
}

.name {
  font-weight: 700;
}

.profile small {
  color: #9e9e9e;
}

.stats {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
}

.stats div {
  text-align: center;
}

.stats strong {
  display: block;
}

.stats span {
  color: #a3a3a3;
  font-size: 12px;
}

.menu {
  margin-top: 12px;
  display: grid;
  gap: 4px;
}

.menu a {
  padding: 10px;
  border-radius: 12px;
  color: #888;
}

.menu a.active,
.menu a:hover {
  background: var(--yellow-soft);
  color: var(--pink-strong);
}

.tabs {
  display: flex;
  gap: 8px;
  padding: 18px;
  border-bottom: 1px solid rgba(255, 209, 220, 0.2);
}

.tabs button {
  padding: 10px 20px;
  border: 0;
  background: transparent;
  border-radius: 999px;
  color: #888;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tabs button.active {
  background: var(--pink-main);
  color: #fff;
}

.order-list {
  padding: 18px;
}

ul.order-item-lines {
  list-style: none;
  margin: 0 0 12px;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

ul.order-item-lines li {
  display: flex;
  gap: 10px;
  align-items: center;
  background: #f9f8fa;
  border-radius: 12px;
  padding: 8px 12px;
  border: 1px solid rgba(255, 209, 220, 0.2);
}

.it-img {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.it-main {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.it-name {
  font-size: 14px;
  color: #333;
  word-break: break-all;
}

.it-sub {
  font-size: 12px;
  color: #9a9a9a;
}

.order-card {
  border: 1px solid rgba(255, 209, 220, 0.2);
  border-radius: 20px;
  padding: 20px;
  margin-bottom: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 209, 220, 0.15);
  margin-bottom: 16px;
}

.order-no {
  font-weight: 600;
  color: #666;
}

.order-time {
  color: #999;
  font-size: 13px;
}

.order-status {
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
}

.status-0 {
  background: #fff3cd;
  color: #ff6b6b;
}

.status-1 {
  background: #fff8e1;
  color: #ffc107;
}

.status-2 {
  background: #d1ecf1;
  color: #0c63e4;
}

.status-3 {
  background: #e2e3e5;
  color: #adb5bd;
}

.status-4 {
  background: #d1e7dd;
  color: #0d6efd;
}

.order-items {
  display: grid;
  gap: 16px;
}

.order-item {
  display: grid;
  grid-template-columns: 100px 1fr;
  gap: 16px;
  padding: 12px;
  background: #f8f8f8;
  border-radius: 14px;
}

.order-item img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 12px;
}

.item-info h4 {
  margin: 0 0 6px;
  font-size: 15px;
}

.item-info p {
  margin: 0 0 8px;
  color: #999;
  font-size: 13px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  color: var(--pink-strong);
  font-weight: 700;
  font-size: 18px;
}

.quantity {
  color: #999;
  font-size: 13px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 209, 220, 0.15);
}

.total {
  color: #666;
  font-size: 14px;
}

.total strong {
  color: var(--pink-strong);
  font-size: 20px;
  margin-left: 4px;
}

.actions {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 8px 18px;
  border: 1px solid rgba(255, 209, 220, 0.4);
  border-radius: 999px;
  background: #fff;
  color: #666;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn:hover {
  border-color: var(--pink-main);
  color: var(--pink-main);
}

.btn.primary {
  background: var(--pink-main);
  color: #fff;
  border-color: var(--pink-main);
}

.btn.primary:hover {
  background: var(--pink-strong);
  border-color: var(--pink-strong);
  color: #fff;
}

.btn.danger {
  border-color: #f3b3b3;
  color: #cc4b4b;
}

.btn.danger:hover {
  border-color: #e57373;
  color: #d32f2f;
}

.empty {
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty p {
  color: #999;
  margin: 0 0 24px;
}

.empty .btn {
  display: inline-block;
  padding: 12px 32px;
}

@media (max-width: 1100px) {
  .body {
    grid-template-columns: 1fr;
  }
}
</style>
