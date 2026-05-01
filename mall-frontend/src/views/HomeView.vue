<template>
  <div class="page-home">
    <header class="top-nav">
      <div class="container nav-inner">
        <div class="left">
          <router-link class="logo" to="/">🍰 甜谧时分</router-link>
          <nav class="links">
            <router-link to="/">首页</router-link>
            <router-link to="/category">甜品分类</router-link>
            <router-link to="/all-products">全部甜品</router-link>
            <a href="#">限定专题</a>
            <router-link to="/coupon-center">领券中心</router-link>
          </nav>
        </div>
        <div class="right">
          <input class="search" placeholder="搜索治愈系甜点..." />
          <router-link class="icon-link" to="/checkout">🛒<span class="dot">{{ cartCount }}</span></router-link>
          <router-link class="icon-link" to="/user-center">👤<span class="dot"></span></router-link>
        </div>
      </div>
    </header>

    <section class="container hero-wrap">
      <div class="hero-banner">
        <img
          src="https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg"
          alt="banner"
        />
        <div class="overlay">
          <span class="chip">2026 春季限定 · 樱花季</span>
          <h1>一口咬下<br /><span>春天的治愈力</span></h1>
          <p>精选日本宇治抹茶与特级晚樱，45分钟同城即达，让甜蜜准时在舌尖绽放。</p>
          <div class="actions">
            <button class="pill-btn pink-btn">立即选购</button>
            <button class="pill-btn plain-btn">了解背后的故事</button>
          </div>
        </div>
      </div>
    </section>

    <section class="container city-bar card">
      <div>
        <strong>当前配送至：</strong> 上海市 静安区 嘉里中心
      </div>
      <div>今日最快 <strong class="pink">45分钟</strong> 送达</div>
      <div class="avatars">刚刚有128位邻居下单了</div>
    </section>

    <section class="container scene-section">
      <div class="title-row">
        <div>
          <h2>按场景挑选</h2>
          <p>总有一款甜蜜，懂你的每一个瞬间</p>
        </div>
      </div>
      <div class="scene-grid">
        <div v-for="scene in scenes" :key="scene.title" class="scene-item">
          <img :src="scene.image" :alt="scene.title" />
          <div class="mask">
            <p>{{ scene.en }}</p>
            <h3>{{ scene.title }}</h3>
          </div>
        </div>
      </div>
    </section>

    <section class="container hot-section">
      <div class="title-row">
        <h2>口碑必买</h2>
        <span class="chip hot-chip">HOT LIST</span>
      </div>
      <div class="product-grid">
        <article v-for="item in products" :key="item.id" class="product-card">
          <router-link :to="`/detail/${item.id}`" class="image-box">
            <img :src="item.image" :alt="item.title" />
          </router-link>
          <router-link :to="`/detail/${item.id}`"><h3>{{ item.title }}</h3></router-link>
          <p class="sub">{{ item.sub }}</p>
          <div class="row">
            <strong class="price">¥{{ item.price }}</strong>
            <small>⭐ {{ item.rate }}</small>
          </div>
        </article>
      </div>
    </section>

    <section class="benefit">
      <div class="container benefit-grid">
        <div v-for="item in benefits" :key="item.title" class="benefit-item">
          <div class="icon">{{ item.icon }}</div>
          <h4>{{ item.title }}</h4>
          <p>{{ item.text }}</p>
        </div>
      </div>
    </section>

    <footer class="footer">
      <div class="container footer-top">
        <div class="brand-col">
          <div class="logo">🍰 甜谧时分</div>
          <p>我们致力于把每一份关于甜点的梦想，精准无误地送到您的手中。</p>
        </div>
        <div>
          <h5>关于我们</h5>
          <a href="#">品牌故事</a>
          <a href="#">食材溯源</a>
          <a href="#">加入我们</a>
        </div>
        <div>
          <h5>服务保障</h5>
          <a href="#">配送政策</a>
          <a href="#">售后流程</a>
          <a href="#">常见问题</a>
        </div>
        <div>
          <h5>关注我们</h5>
          <p>微信 / 微博 / 小红书</p>
        </div>
      </div>
      <div class="container copyright">© 2026 甜谧时分 Sweet Moments. All Rights Reserved.</div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useCartStore } from '../stores/cart';
import { productApi } from '../api';
import { toDisplayProduct, type DisplayProduct } from '../utils/productMap';
import { toastError } from '../utils/feedback';

const cartStore = useCartStore();
const cartCount = computed(() => cartStore.count);
const products = ref<DisplayProduct[]>([]);

onMounted(async () => {
  try {
    const page = await productApi.productPage({ pageNum: 1, pageSize: 8, status: 1 });
    products.value = (page.records || []).map(toDisplayProduct);
  } catch (e) {
    const msg =
      e instanceof Error ? e.message : '首页商品加载失败，请确认网关与商品服务可用';
    toastError(msg);
  }
});

const scenes = [
  {
    title: '生日惊喜',
    en: 'BIRTHDAY',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/ca225cc290c94f9a9babfacddcb42f21.jpg'
  },
  {
    title: '午后茶歇',
    en: 'AFTERNOON TEA',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/cf1ab0376ffa4c6b9ebbb67724f6d985.jpg'
  },
  {
    title: '约会必备',
    en: 'ROMANCE',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/394be45394764308b7f5e314f8b0ffcf.jpg'
  },
  {
    title: '独处时刻',
    en: 'SELF-REWARD',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/1bc304a559764692b64695b14dcd252d.jpg'
  }
];

const benefits = [
  { icon: '🧊', title: '全程冷链', text: '0-4℃ 恒温配送，保持最佳口感' },
  { icon: '🌿', title: '天然食材', text: '动物奶油，0反式脂肪酸' },
  { icon: '👩‍🍳', title: '当日现做', text: '拒绝隔夜，新鲜看得见' },
  { icon: '⚡', title: '极速达', text: '同城最快45分钟送达' }
];
</script>

<style scoped>
.top-nav {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(255, 209, 220, 0.22);
}

.nav-inner,
.left,
.right,
.links {
  display: flex;
  align-items: center;
}

.nav-inner {
  justify-content: space-between;
  height: 80px;
}

.left {
  gap: 30px;
}

.logo {
  font-size: 30px;
  font-weight: 800;
  color: var(--pink-strong);
}

.links {
  gap: 18px;
  font-size: 14px;
}

.links a.router-link-active,
.links a:hover {
  color: var(--pink-strong);
}

.right {
  gap: 12px;
}

.search {
  width: 260px;
  border-radius: 999px;
  border: 0;
  padding: 10px 16px;
  background: rgba(255, 248, 225, 0.7);
}

.icon-link {
  position: relative;
  font-size: 24px;
}

.dot {
  position: absolute;
  right: -6px;
  top: -4px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  font-size: 10px;
  color: #fff;
  background: #f87171;
  display: grid;
  place-items: center;
}

.hero-wrap {
  margin-top: 26px;
}

.hero-banner {
  position: relative;
  height: 500px;
  border-radius: 40px;
  overflow: hidden;
  box-shadow: 0 16px 38px rgba(255, 209, 220, 0.3);
}

.hero-banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.65), rgba(255, 255, 255, 0.1));
  padding: 84px;
  max-width: 760px;
}

.overlay h1 {
  font-size: clamp(36px, 5vw, 62px);
  line-height: 1.12;
  margin: 14px 0;
}

.overlay h1 span,
.pink {
  color: var(--pink-strong);
}

.overlay p {
  color: #5f6368;
  max-width: 520px;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 22px;
}

.plain-btn {
  background: #fff;
  color: #777;
  border: 1px solid rgba(255, 209, 220, 0.4);
}

.city-bar {
  margin-top: 22px;
  padding: 20px;
  display: grid;
  grid-template-columns: 1.3fr 1fr 1fr;
  gap: 12px;
  align-items: center;
}

.avatars {
  text-align: right;
  color: #999;
  font-size: 12px;
}

.scene-section,
.hot-section {
  margin-top: 66px;
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
}

.title-row h2 {
  margin: 0;
  font-size: 34px;
}

.title-row p {
  margin: 6px 0 0;
  color: #aaa;
}

.scene-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.scene-item {
  border-radius: 28px;
  overflow: hidden;
  height: 360px;
  position: relative;
}

.scene-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.mask {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  color: #fff;
  padding: 20px;
  background: linear-gradient(0deg, rgba(0, 0, 0, 0.44), transparent 55%);
}

.mask p {
  margin: 0;
  font-size: 11px;
}

.mask h3 {
  margin: 2px 0 0;
  font-size: 28px;
}

.hot-chip {
  background: var(--yellow-soft);
  color: #d6a300;
  font-weight: 700;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.product-card .image-box {
  display: block;
  height: 260px;
  border-radius: 18px;
  overflow: hidden;
  background: #f9f5f0;
}

.product-card .image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-card h3 {
  margin: 10px 0 4px;
}

.sub {
  margin: 0;
  color: #a2a2a2;
  font-size: 12px;
}

.price {
  color: var(--pink-strong);
}

.benefit {
  margin: 80px 0;
  background: rgba(255, 248, 225, 0.35);
  padding: 50px 0;
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.benefit-item {
  text-align: center;
}

.benefit-item .icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: #fff;
  margin: 0 auto 12px;
  display: grid;
  place-items: center;
  font-size: 30px;
}

.benefit-item p {
  color: #999;
  font-size: 12px;
}

.footer {
  background: #fff;
  border-top: 1px solid #f4f4f4;
  padding-top: 60px;
}

.footer-top {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 20px;
}

.footer-top h5 {
  margin: 0 0 10px;
}

.footer-top a,
.footer-top p {
  display: block;
  color: #8f8f8f;
  margin: 6px 0;
  font-size: 14px;
}

.brand-col p {
  max-width: 320px;
}

.copyright {
  margin-top: 24px;
  border-top: 1px solid #f6f6f6;
  padding: 18px 0;
  color: #9b9b9b;
  font-size: 12px;
}

@media (max-width: 1100px) {
  .scene-grid,
  .product-grid,
  .benefit-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-top {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 800px) {
  .links,
  .search {
    display: none;
  }

  .overlay {
    padding: 30px;
  }

  .city-bar {
    grid-template-columns: 1fr;
  }

  .avatars {
    text-align: left;
  }

  .scene-grid,
  .product-grid,
  .benefit-grid,
  .footer-top {
    grid-template-columns: 1fr;
  }
}
</style>
