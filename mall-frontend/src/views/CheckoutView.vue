<template>
  <div class="checkout-page">
    <header class="top-nav">
      <div class="container nav-inner">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <div class="steps">1.确认订单 → 2.完成支付 → 3.等待送达</div>
      </div>
    </header>

    <main class="container body">
      <section class="left">
        <div class="card block">
          <div class="head">
            <h2>配送地址</h2>
            <router-link to="/address-manage">管理地址</router-link>
          </div>
          <p v-if="addrLoading" class="muted">加载地址中…</p>
          <div v-else-if="selectedAddress" class="address active">
            <strong
              >{{ selectedAddress.receiver }} {{ formatPhoneShow(selectedAddress.phone) }}</strong
            >
            <p>{{ fullAddressLine(selectedAddress) }}</p>
          </div>
          <div v-else class="address empty-hint">
            <p>暂无可用收货地址</p>
            <router-link class="link" to="/address-manage">去添加</router-link>
          </div>
        </div>

        <div class="card block">
          <h2>配送时效</h2>
          <div class="time-grid">
            <div class="time-item active">
              <strong>立即送达</strong>
              <small>尽快为您安排（示例）</small>
            </div>
            <div class="time-item">
              <strong>预约时间</strong>
              <small>以商家实际配送能力为准</small>
            </div>
          </div>
        </div>

        <div class="card block">
          <h2>商品清单</h2>
          <p v-if="cartLoading" class="muted">加载购物车中…</p>
          <template v-else-if="cartArray.length > 0">
            <article class="line-item" v-for="item in cartArray" :key="item.cartId">
              <img :src="item.image" :alt="item.title" />
              <div class="info">
                <h4>{{ item.title }}</h4>
                <p v-if="item.spec">{{ item.spec }}</p>
              </div>
              <div class="amount">
                <strong>¥{{ item.price.toFixed(2) }}</strong>
                <small>x {{ item.quantity }}</small>
              </div>
            </article>
          </template>
          <template v-else>
            <p class="muted">购物车是空的，请先选购商品</p>
            <router-link to="/all-products" class="link">去购物</router-link>
          </template>
        </div>

        <div class="card block">
          <h2>订单备注</h2>
          <p class="muted small">当前订单接口暂无备注字段，仅本地显示，不会提交到服务器。</p>
          <textarea v-model="orderRemark" placeholder="如有需要可先自行记录" />
        </div>
      </section>

      <aside class="right card">
        <h3>费用详情</h3>
        <div class="fee-row">
          <span>商品总计</span><span>¥{{ fmtMoney(goodsSubtotal) }}</span>
        </div>
        <div class="fee-row">
          <span>配送费</span
          ><span
            ><del>¥15.00</del> <strong class="no-fee">¥{{ fmtMoney(0) }}</strong></span
          >
        </div>
        <div class="fee-row"><span>优惠券折扣</span><span class="green">-¥{{ fmtMoney(0) }}</span></div>
        <div class="total">
          <span>实付金额</span
          ><strong>¥{{ fmtMoney(payAmount) }}</strong>
        </div>
        <button
          class="submit"
          :disabled="submitting || !selectedAddress || cartLoading || cartArray.length === 0"
          @click="submitOrder"
        >
          {{ submitting ? '提交中…' : '提交订单' }}
        </button>
        <p v-if="submitError" class="err">{{ submitError }}</p>
        <p class="agree">点击提交订单即表示您同意《甜谧时分用户协议》和《隐私权政策》</p>
      </aside>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { useCartStore } from '../stores/cart';
import { addressApi, cartApi, orderApi, orderItemApi } from '../api';
import { storeToRefs } from 'pinia';
import type { CartApi, UserAddressApi } from '../api/types';
import { toastError, toastSuccess } from '../utils/feedback';

const route = useRoute();
const router = useRouter();
const { userId } = storeToRefs(useAuthStore());
const cart = useCartStore();
const orderRemark = ref('');

const addrLoading = ref(true);
const selectedAddress = ref<UserAddressApi | null>(null);
const submitting = ref(false);
const submitError = ref<string | null>(null);

/** 结算页展示行：与后端购物车行对应，下单时用 `id` 作 productId */
interface CheckoutCartLine {
  cartId: number;
  id: number;
  title: string;
  price: number;
  image: string;
  quantity: number;
  spec?: string;
}

const cartArray = ref<CheckoutCartLine[]>([]);
const cartLoading = ref(false);

const goodsSubtotal = computed(() => cartArray.value.reduce((s, i) => s + i.price * i.quantity, 0));
const payAmount = computed(() => goodsSubtotal.value);

void orderRemark;

function mapCartRecordToLine(c: CartApi): CheckoutCartLine | null {
  if (c.id == null || c.productId == null) {
    return null;
  }
  const price = typeof c.price === 'string' ? parseFloat(c.price) : Number(c.price);
  return {
    cartId: Number(c.id),
    id: Number(c.productId),
    title: (c.productName || '').trim() || '商品',
    price: Number.isFinite(price) ? price : 0,
    image: (c.productImage || '').trim(),
    quantity: Math.max(1, Math.floor(Number(c.quantity)) || 1),
    spec: undefined
  };
}

function fmtMoney(n: number) {
  return n.toFixed(2);
}

function fullAddressLine(a: UserAddressApi) {
  return [a.province, a.city, a.area, a.detail].filter(Boolean).join(' ').replace(/\s+/g, ' ');
}

function formatPhoneShow(phone: string) {
  if (phone && phone.length >= 11) {
    return phone.slice(0, 3) + '****' + phone.slice(-4);
  }
  return phone;
}

async function loadCartArray() {
  if (userId.value == null) {
    cartArray.value = [];
    return;
  }
  cartLoading.value = true;
  try {
    const res = await cartApi.page({ pageNum: 1, pageSize: 200 });
    const rows = (res.records || []).map(mapCartRecordToLine).filter((x): x is CheckoutCartLine => x != null);
    cartArray.value = rows;
  } catch (error) {
    cartArray.value = [];
    const m = error instanceof Error ? error.message : '加载购物车失败';
    toastError(m);
  } finally {
    cartLoading.value = false;
  }
}

async function resolveAddress(uid: number) {
  const q = route.query.addressId;
  const fromQuery = parseInt(String(Array.isArray(q) ? q[0] : q || ''), 10);
  if (!Number.isNaN(fromQuery)) {
    const one = await addressApi.getById(fromQuery);
    if (one && one.userId === uid) {
      selectedAddress.value = one;
      return;
    }
  }
  const p = await addressApi.page({ pageNum: 1, pageSize: 50, userId: uid });
  const rows = p.records || [];
  const d = rows.find((x) => x.isDefault === 1) ?? rows[0];
  selectedAddress.value = d || null;
}

onMounted(() => {
  if (userId.value == null) {
    void router.push({ name: 'login', query: { redirect: '/checkout' } });
    return;
  }
  void loadCartArray();
  void (async () => {
    addrLoading.value = true;
    submitError.value = null;
    try {
      await resolveAddress(userId.value!);
    } catch (e) {
      const m = e instanceof Error ? e.message : '加载地址失败';
      submitError.value = m;
      toastError(m);
      selectedAddress.value = null;
    } finally {
      addrLoading.value = false;
    }
  })();
});

watch(
  () => route.query.addressId,
  () => {
    const uid = userId.value;
    if (uid == null) {
      return;
    }
    void (async () => {
      addrLoading.value = true;
      try {
        await resolveAddress(uid);
      } finally {
        addrLoading.value = false;
      }
    })();
  }
);

function snapshotProductName(item: CheckoutCartLine) {
  const t = (item.title || '').trim();
  const s = (item.spec || '').trim();
  if (s) {
    return `${t} / ${s}`;
  }
  return t;
}

async function submitOrder() {
  const uid = userId.value;
  if (uid == null) {
    void router.push({ name: 'login', query: { redirect: '/checkout' } });
    return;
  }
  const addr = selectedAddress.value;
  if (addr == null) {
    submitError.value = '请添加收货地址';
    return;
  }
  const lines = cartArray.value;
  if (lines.length === 0) {
    submitError.value = '请先添加商品到购物车';
    return;
  }
  submitting.value = true;
  submitError.value = null;
  const lineSum = lines.reduce((s, i) => s + i.price * i.quantity, 0);
  const totalStr = lineSum.toFixed(2);
  const addrText = fullAddressLine(addr);
  const orderBody = {
    userId: uid,
    totalAmount: totalStr,
    payAmount: totalStr,
    payType: 0,
    status: 0,
    receiver: addr.receiver,
    phone: addr.phone,
    address: addrText
  };
  try {
    const created = await orderApi.create(orderBody);
    const orderNo = created.orderNo;
    const orderId = created.id != null ? Number(created.id) : NaN;
    if (!orderNo || Number.isNaN(orderId)) {
      throw new Error('已创建订单但未返回订单号或ID，请稍后在「我的订单」中查看。');
    }
    for (const item of lines) {
      const lineTotal = (item.price * item.quantity).toFixed(2);
      await orderItemApi.save({
        orderId,
        orderNo,
        productId: item.id,
        productName: snapshotProductName(item),
        productImage: item.image || null,
        price: item.price.toFixed(2),
        quantity: item.quantity,
        totalPrice: lineTotal
      });
    }
    cartArray.value = [];
    cart.clear();
    toastSuccess('订单提交成功');
    void router.push({ name: 'myOrders' });
  } catch (e) {
    const m = e instanceof Error ? e.message : '提交失败';
    submitError.value = m;
    toastError(m);
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.top-nav {
  background: #fff;
  border-bottom: 1px solid #f2f2f2;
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

.steps {
  color: #a0a0a0;
  font-size: 13px;
}

.body {
  margin-top: 30px;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.block {
  padding: 20px;
  margin-bottom: 14px;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.head a {
  color: var(--pink-strong);
  font-size: 12px;
}

.muted {
  color: #9a9a9a;
  font-size: 14px;
  margin: 0 0 6px;
}

.muted.small {
  font-size: 12px;
  margin: 0 0 6px;
}

.empty-hint {
  margin-top: 10px;
  text-align: center;
}

.empty-hint .link,
.link {
  color: var(--pink-strong);
  text-decoration: underline;
  display: inline-block;
  margin-top: 4px;
}

.address {
  margin-top: 10px;
  border-radius: 14px;
  background: #fafafa;
  padding: 14px;
  border: 2px solid transparent;
}

.address.active {
  background: rgba(255, 248, 225, 0.6);
  border-color: rgba(255, 209, 220, 0.5);
}

.address p {
  margin: 6px 0 0;
  color: #868686;
  font-size: 14px;
}

.time-grid {
  margin-top: 10px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.time-item {
  border: 1px solid #eee;
  border-radius: 14px;
  padding: 12px;
}

.time-item.active {
  background: rgba(255, 248, 225, 0.6);
  border-color: rgba(255, 209, 220, 0.5);
}

.time-item small {
  display: block;
  color: #9d9d9d;
}

.line-item {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 80px 1fr auto;
  gap: 10px;
  align-items: center;
}

.line-item img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 16px;
}

.info h4 {
  margin: 0;
}

.info p {
  margin: 6px 0 0;
  color: #9c9c9c;
  font-size: 12px;
}

.amount {
  text-align: right;
}

.amount strong {
  color: var(--pink-strong);
}

.amount small {
  display: block;
  color: #a0a0a0;
}

textarea {
  margin-top: 10px;
  width: 100%;
  min-height: 120px;
  border: 0;
  border-radius: 14px;
  background: #f8f8f8;
  padding: 12px;
}

.right {
  position: sticky;
  top: 110px;
  height: fit-content;
  padding: 24px;
  border-radius: 34px;
  box-shadow: 0 14px 32px rgba(255, 209, 220, 0.25);
}

.fee-row {
  display: flex;
  justify-content: space-between;
  margin: 10px 0;
  color: #8f8f8f;
}

.fee-row del {
  color: #ccc;
  margin-right: 6px;
}

.no-fee {
  font-weight: 600;
  color: #333;
}

.green {
  color: #22c55e;
}

.total {
  margin-top: 12px;
  border-top: 1px solid #f2f2f2;
  padding-top: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total strong {
  color: var(--pink-strong);
  font-size: 34px;
}

.submit {
  margin-top: 12px;
  width: 100%;
  border: 0;
  border-radius: 16px;
  background: var(--pink-main);
  color: #fff;
  padding: 16px;
  font-weight: 700;
}

.submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.err {
  margin-top: 8px;
  color: #c62828;
  font-size: 13px;
}

.agree {
  margin-top: 10px;
  color: #afafaf;
  font-size: 11px;
  text-align: center;
}

@media (max-width: 980px) {
  .body,
  .time-grid {
    grid-template-columns: 1fr;
  }

  .steps {
    display: none;
  }
}
</style>
