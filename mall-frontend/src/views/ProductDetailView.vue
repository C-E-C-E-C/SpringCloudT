<template>
  <div class="detail-page">
    <header class="mini-nav">
      <div class="container nav-inner">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <div class="right-links">
          <router-link to="/checkout">🛒<span class="dot"></span></router-link>
          <router-link to="/user-center">👤<span class="dot"></span></router-link>
        </div>
      </div>
    </header>

    <main
      class="container section detail-main"
      v-loading="pageLoading"
      element-loading-text="加载商品信息…"
      element-loading-background="rgba(255, 254, 248, 0.82)"
    >
      <div v-if="loadError" class="load-fail card">
        <p class="load-fail-title">商品加载失败</p>
        <p class="load-fail-msg">{{ loadError }}</p>
        <button type="button" class="btn primary retry-btn" @click="reload">重新加载</button>
        <router-link to="/all-products" class="link-muted">返回全部甜品</router-link>
      </div>

      <div v-else class="layout">
        <section class="left">
            <div class="main-img"><img :src="display.mainImage" :alt="display.title" /></div>
          <div class="thumbs">
            <img v-for="(img, idx) in display.thumbs" :key="idx" :src="img" :alt="`thumb-${idx}`" />
          </div>
        </section>

        <section class="right">
          <div class="meta-row">
            <span class="chip">店长推荐</span>
            <small>库存：{{ display.stock }}件</small>
          </div>
          <h1>{{ display.title }}</h1>
          <p class="desc">{{ display.desc }}</p>
          <div class="price-row">
            <strong class="price">¥{{ display.price }}</strong>
            <span class="origin">¥{{ display.origin }}</span>
            <span class="chip discount">限时8折</span>
          </div>

          <div class="specs">
            <div>
              <h3>甜度选择</h3>
              <div class="options">
                <button v-for="opt in sweetOptions" :key="opt" class="opt" :class="{ active: sweet === opt }" @click="sweet = opt">{{ opt }}</button>
              </div>
            </div>
            <div>
              <h3>规格/包装</h3>
              <div class="options">
                <button v-for="opt in packOptions" :key="opt" class="opt" :class="{ active: pack === opt }" @click="pack = opt">{{ opt }}</button>
              </div>
            </div>
          </div>

          <div class="delivery card">
            <div class="delivery-head">预约配送时间 <small>上海静安 · 45min必达</small></div>
            <div class="delivery-row">
              <select>
                <option>今天 (04月01日)</option>
                <option>明天 (04月02日)</option>
                <option>后天 (04月03日)</option>
              </select>
              <select>
                <option>立即配送 (约15:30送达)</option>
                <option>16:00 - 17:00</option>
                <option>17:00 - 18:00</option>
              </select>
            </div>
          </div>

          <div class="action-row">
            <!-- <div class="qty">
              
              <button @click="count = Math.max(1, count - 1)">-</button>
              <input v-model.number="count" type="number" min="1" />
              <button @click="count += 1">+</button>
            </div> -->

            <button
              type="button"
              class="btn secondary"
              :disabled="addToCartLocked"
              @click="onAddToCart"
            >
              {{ addToCartLoading ? '加入中…' : '加入购物车' }}
            </button>
            <router-link class="btn primary" to="/checkout">立即下单</router-link>
            <button type="button" class="heart" aria-label="收藏">♡</button>
          </div>
        </section>
      </div>

      <section v-if="!loadError" class="detail-content">
        <div class="tabs">
          <button class="active">商品详情</button>
          <button>用户评价 (1.5k+)</button>
          <button>服务保障</button>
        </div>
        <div class="article">
          <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/e051dc38d7024dfc97114482be8b7aee.jpg" alt="detail-1" />
          <blockquote>“我们相信，最纯粹的食材才能触动内心最柔软的地方。”</blockquote>
          <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/1f3278ab9a5c4f11adbff1eb129783a8.jpg" alt="detail-2" />
        </div>
      </section>

      <section v-if="!loadError" class="guess">
        <h2>猜你喜欢搭配</h2>
        <div class="guess-grid">
          <article v-for="item in guess" :key="item.title">
            <img :src="item.image" :alt="item.title" />
            <h4>{{ item.title }}</h4>
            <p>¥{{ item.price }}</p>
          </article>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { cartApi, getToken, productApi } from '../api';
import type { ProductApi } from '../api/types';
import { toDetailProduct } from '../utils/productMap';
import { useAuthStore } from '../stores/auth';
import { useCartStore } from '../stores/cart';
import { toastError, toastSuccess, toastWarning } from '../utils/feedback';

const emptyProduct = (): ProductApi => ({
  id: 0,
  name: '加载中',
  categoryId: 0,
  price: 0,
  marketPrice: 0,
  stock: 0,
  mainImage: null,
  sliderImages: null,
  detail: '加载中',
  status: 1,
  farmerId: null
});

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const cart = useCartStore();
const productRaw = ref<ProductApi | null>(null);
const display = ref(toDetailProduct(emptyProduct()));
const pageLoading = ref(false);
const loadError = ref<string | null>(null);
const addToCartLoading = ref(false);

const addToCartLocked = computed(
  () =>
    pageLoading.value ||
    !!loadError.value ||
    addToCartLoading.value ||
    productRaw.value == null ||
    !productRaw.value.id ||
    productRaw.value.id === 0
);

function reload() {
  loadError.value = null;
  void load();
}

function numPrice(p: number | string) {
  return typeof p === 'number' ? p : parseFloat(String(p)) || 0;
}

/** 规格里的「+¥15」等加价（仅做简易解析，与页面上方选项一致） */
function extraFromPack(packLabel: string) {
  const m = packLabel.match(/\+[¥￥]?\s*(\d+(?:\.\d+)?)/);
  if (m) {
    return parseFloat(m[1]) || 0;
  }
  return 0;
}

async function onAddToCart() {
  const p = productRaw.value;
  if (p == null || !p.id) {
    toastWarning('商品信息未加载完成，请稍后重试');
    return;
  }
  const token = getToken();
  if (!token) {
    toastWarning('请先登录');
    void router.push({ name: 'login', query: { redirect: route.fullPath } });
    return;
  }
  const base = numPrice(p.price);
  const linePrice = base + extraFromPack(pack.value);
  const spec = `${sweet.value} / ${pack.value}`;
  const image = (p.mainImage && p.mainImage.trim()) || display.value.mainImage;
  addToCartLoading.value = true;
  try {
    await cartApi.add({
      userId: auth.userId ?? undefined,
      productId: Number(p.id),
      productName: spec ? `${p.name} / ${spec}` : p.name,
      productImage: image,
      price: linePrice.toFixed(2),
      quantity: 1,
      selected: 1
    });
    cart.addToCartItem({
      id: Number(p.id),
      title: p.name,
      price: linePrice,
      image,
      quantity: 1,
      spec
    });
    toastSuccess('已加入购物车');
  } catch (e) {
    toastError(e instanceof Error ? e.message : '加入购物车失败，请稍后重试');
  } finally {
    addToCartLoading.value = false;
  }
}

async function load() {
  const id = parseInt(String(route.params.id), 10);
  if (Number.isNaN(id)) {
    loadError.value = '无效的商品编号';
    productRaw.value = null;
    return;
  }
  pageLoading.value = true;
  loadError.value = null;
  try {
    const p = await productApi.productDetail(id);
    productRaw.value = p;
    display.value = toDetailProduct(p);
  } catch (e) {
    productRaw.value = null;
    loadError.value = e instanceof Error ? e.message : '加载失败，请稍后重试';
  } finally {
    pageLoading.value = false;
  }
}

watch(
  () => route.params.id,
  () => {
    void load();
  },
  { immediate: true }
);

const sweetOptions = ['无糖(代糖)', '标准甜度', '多糖'];
const packOptions = ['4件分享装', '8件聚会装', '精致礼盒装 (+¥15)'];
const sweet = ref('标准甜度');
const pack = ref('4件分享装');
const count = ref(1);

const guess = [
  {
    title: '伯爵红茶 (500ml)',
    price: '22.00',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/917235c6c612443985a672e026fe6c72.jpg'
  },
  {
    title: '海盐芝士泡芙',
    price: '39.00',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/a470f69033ae487e974ead0cf9118a43.jpg'
  },
  {
    title: '抹茶奶冻杯',
    price: '26.00',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/34e3a2bbe9454bde804c96beb9bfb311.jpg'
  },
  {
    title: '甜橙奶酪卷',
    price: '35.00',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/cf1ab0376ffa4c6b9ebbb67724f6d985.jpg'
  }
];
</script>

<style scoped>
.mini-nav {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(255, 209, 220, 0.24);
  position: sticky;
  top: 0;
  z-index: 20;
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
  gap: 14px;
  font-size: 24px;
}

.section {
  padding: 44px 0;
}

.layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
}

.main-img {
  border-radius: 40px;
  overflow: hidden;
  aspect-ratio: 1/1;
  background: #f7f7f7;
}

.main-img img,
.thumbs img,
.article img,
.guess img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbs {
  margin-top: 18px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.thumbs img {
  border-radius: 14px;
  aspect-ratio: 1/1;
  border: 2px solid rgba(255, 209, 220, 0.36);
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.right h1 {
  font-size: 42px;
  margin: 14px 0;
}

.desc {
  color: #777;
  line-height: 1.75;
}

.price-row {
  margin: 20px 0;
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price {
  color: var(--pink-strong);
  font-size: 42px;
}

.origin {
  text-decoration: line-through;
  color: #bbb;
}

.discount {
  background: rgba(255, 209, 220, 0.2);
  color: var(--pink-strong);
}

.specs {
  display: grid;
  gap: 20px;
}

.specs h3 {
  margin-bottom: 8px;
  font-size: 14px;
}

.options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.opt {
  border-radius: 12px;
  border: 1px solid #eee;
  background: #fff;
  padding: 9px 14px;
  cursor: pointer;
}

.opt.active {
  background: var(--pink-main);
  color: #fff;
  border-color: var(--pink-main);
}

.delivery {
  margin-top: 16px;
  padding: 16px;
}

.delivery-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-weight: 700;
}

.delivery-head small {
  color: #888;
  font-weight: 400;
}

.delivery-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.delivery select {
  border-radius: 12px;
  border: 1px solid #eee;
  background: #fafafa;
  padding: 10px;
}

.action-row {
  margin-top: 18px;
  display: grid;
  grid-template-columns: 160px 1fr 1fr 64px;
  gap: 8px;
}

.qty {
  border-radius: 16px;
  background: #f7f7f7;
  display: grid;
  grid-template-columns: 40px 1fr 40px;
  align-items: center;
}

.qty button,
.qty input {
  border: 0;
  background: transparent;
  text-align: center;
  font-size: 20px;
}

.btn {
  border: 0;
  border-radius: 16px;
  display: grid;
  place-items: center;
  font-weight: 700;
  font: inherit;
  cursor: pointer;
  min-height: 48px;
  text-decoration: none;
}

.detail-main {
  min-height: 320px;
}

.load-fail {
  max-width: 480px;
  margin: 48px auto;
  padding: 32px;
  text-align: center;
}

.load-fail-title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 800;
  color: var(--pink-strong);
}

.load-fail-msg {
  margin: 0 0 20px;
  color: #888;
  font-size: 14px;
  line-height: 1.6;
}

.retry-btn {
  width: 100%;
  max-width: 260px;
  margin: 0 auto 14px;
  display: block;
}

.link-muted {
  display: inline-block;
  font-size: 13px;
  color: #999;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.btn.secondary {
  background: rgba(255, 209, 220, 0.2);
  color: var(--pink-strong);
}

.btn.secondary:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.btn.primary {
  background: var(--pink-main);
  color: #fff;
}

.heart {
  border-radius: 16px;
  border: 1px solid #eee;
  background: #fff;
  font-size: 24px;
}

.detail-content {
  margin-top: 70px;
}

.tabs {
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  gap: 18px;
}

.tabs button {
  border: 0;
  background: transparent;
  padding: 18px 10px;
  color: #999;
}

.tabs .active {
  color: var(--pink-strong);
  border-bottom: 2px solid var(--pink-main);
}

.article {
  width: min(800px, 100%);
  margin: 20px auto;
}

.article img {
  border-radius: 34px;
  margin-bottom: 24px;
}

blockquote {
  text-align: center;
  color: #777;
  margin: 30px 0;
  line-height: 1.9;
  font-style: italic;
}

.guess {
  margin: 50px 0 20px;
  border-top: 1px solid #f1f1f1;
  padding-top: 24px;
}

.guess-grid {
  margin-top: 10px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.guess article img {
  border-radius: 18px;
  aspect-ratio: 1/1;
}

.guess h4 {
  margin: 8px 0 4px;
  font-size: 14px;
}

.guess p {
  color: var(--pink-strong);
  margin: 0;
}

@media (max-width: 1000px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .action-row {
    grid-template-columns: 1fr;
  }

  .delivery-row,
  .guess-grid {
    grid-template-columns: 1fr;
  }
}
</style>
