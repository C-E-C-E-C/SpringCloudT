<template>
  <div class="page-theme">
    <header class="top-nav">
      <div class="container nav-inner">
        <div class="left">
          <router-link class="logo" to="/">🍰 甜谧时分</router-link>
          <nav class="links">
            <router-link to="/">首页</router-link>
            <router-link to="/category">甜品分类</router-link>
            <router-link to="/theme" class="active">限定专题</router-link>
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

    <section class="container hero-section">
      <div class="hero-banner">
        <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg" alt="限定专题" />
        <div class="overlay">
          <span class="chip">SEASONAL SPECIAL</span>
          <h1>限定专题<br /><span>季节限定 · 匠心独运</span></h1>
          <p>每一季的限定，都是我们对美好时光的致敬</p>
        </div>
      </div>
    </section>

    <section class="container theme-section">
      <div class="title-row">
        <h2>当季限定</h2>
        <span class="chip">CURRENT SEASON</span>
      </div>

      <div class="theme-grid">
        <div v-for="theme in currentThemes" :key="theme.id" class="theme-card" @click="selectTheme(theme)">
          <div class="image-box">
            <img :src="theme.image" :alt="theme.title" />
            <div class="mask">
              <span class="tag">热卖中</span>
            </div>
          </div>
          <div class="info">
            <h3>{{ theme.title }}</h3>
            <p class="date">{{ theme.date }}</p>
            <p class="desc">{{ theme.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="container theme-section">
      <div class="title-row">
        <h2>往期精选</h2>
        <span class="chip">PAST COLLECTIONS</span>
      </div>

      <div class="theme-grid">
        <div v-for="theme in pastThemes" :key="theme.id" class="theme-card" @click="selectTheme(theme)">
          <div class="image-box">
            <img :src="theme.image" :alt="theme.title" />
            <div class="mask">
              <span class="tag sold-out">已售罄</span>
            </div>
          </div>
          <div class="info">
            <h3>{{ theme.title }}</h3>
            <p class="date">{{ theme.date }}</p>
            <p class="desc">{{ theme.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="container products-section" v-if="selectedTheme">
      <div class="title-row">
        <h2>{{ selectedTheme.title }} - 系列商品</h2>
        <span class="chip">{{ themeProducts.length }}款商品</span>
      </div>

      <div class="product-grid">
        <article v-for="item in themeProducts" :key="item.id" class="product-card">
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
import { ref, computed } from 'vue';
import { useCartStore } from '../stores/cart';

const cartStore = useCartStore();
const cartCount = computed(() => cartStore.count);

const currentThemes = ref([
  {
    id: 1,
    title: '樱花季限定',
    date: '2026.03 - 2026.05',
    description: '精选日本宇治抹茶与特级晚樱，45分钟同城即达',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg'
  },
  {
    id: 2,
    title: '夏日清凉季',
    date: '2026.06 - 2026.08',
    description: '清爽水果与冰凉甜点的完美邂逅',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/37ecfebf99bd4bc985280707af44dd49.jpg'
  },
  {
    id: 3,
    title: '秋日丰收季',
    date: '2026.09 - 2026.11',
    description: '当季新鲜水果与经典口味的融合',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/af01bef0cc7142388af8798ba5668941.jpg'
  }
]);

const pastThemes = ref([
  {
    id: 4,
    title: '冬季暖心季',
    date: '2025.12 - 2026.02',
    description: '温暖人心的冬日特选系列',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/548b040070264c09b48461fbf5785360.jpg'
  },
  {
    id: 5,
    title: '情人节限定',
    date: '2026.02',
    description: '为爱而生的浪漫系列',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/b6356dfb0abb42b3ad312bc51921db90.jpg'
  },
  {
    id: 6,
    title: '新年限定',
    date: '2026.01',
    description: '新年新气象，甜蜜开年',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/ca225cc290c94f9a9babfacddcb42f21.jpg'
  }
]);

const selectedTheme = ref<any>(null);

const allProducts = [
  {
    id: 1,
    title: '草莓雪域提拉米苏',
    sub: '宇治抹茶 / 6英寸',
    price: '188.00',
    rate: '4.9',
    themeId: 1,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/548b040070264c09b48461fbf5785360.jpg'
  },
  {
    id: 2,
    title: '初夏海盐柠檬塔',
    sub: '清爽酸甜 / 4件装',
    price: '89.00',
    rate: '4.8',
    themeId: 2,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/37ecfebf99bd4bc985280707af44dd49.jpg'
  },
  {
    id: 3,
    title: '榛果黑巧慕斯',
    sub: '浓醇黑巧 / 6英寸',
    price: '218.00',
    rate: '5.0',
    themeId: 3,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/af01bef0cc7142388af8798ba5668941.jpg'
  },
  {
    id: 4,
    title: '法式莫兰迪马卡龙礼盒',
    sub: '礼盒装 / 12枚',
    price: '158.00',
    rate: '4.7',
    themeId: 5,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/b6356dfb0abb42b3ad312bc51921db90.jpg'
  },
  {
    id: 5,
    title: '纽约重芝士蛋糕',
    sub: '经典原味 / 6英寸',
    price: '168.00',
    rate: '4.8',
    themeId: 6,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/ca225cc290c94f9a9babfacddcb42f21.jpg'
  },
  {
    id: 6,
    title: '手工曲奇礼盒',
    sub: '混合口味 / 24片',
    price: '98.00',
    rate: '4.6',
    themeId: 4,
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/cf1ab0376ffa4c6b9ebbb67724f6d985.jpg'
  }
];

const themeProducts = computed(() => {
  if (!selectedTheme.value) return [];
  return allProducts.filter(p => p.themeId === selectedTheme.value.id);
});

const selectTheme = (theme: any) => {
  selectedTheme.value = theme;
  window.scrollTo({ top: 800, behavior: 'smooth' });
};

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

.hero-section {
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
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.overlay h1 {
  font-size: clamp(36px, 5vw, 62px);
  line-height: 1.12;
  margin: 14px 0;
}

.overlay h1 span {
  color: var(--pink-strong);
}

.overlay p {
  color: #5f6368;
  max-width: 520px;
  font-size: 18px;
}

.theme-section,
.products-section {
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

.chip {
  background: var(--yellow-soft);
  color: #d6a300;
  font-weight: 700;
}

.theme-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.theme-card {
  background: #fff;
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(255, 209, 220, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
}

.theme-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(255, 209, 220, 0.3);
}

.theme-card .image-box {
  position: relative;
  height: 280px;
  overflow: hidden;
}

.theme-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.theme-card:hover img {
  transform: scale(1.05);
}

.theme-card .mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(0deg, rgba(0, 0, 0, 0.3), transparent);
  display: flex;
  align-items: flex-end;
  padding: 20px;
}

.theme-card .tag {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  background: rgba(255, 182, 193, 0.9);
  padding: 6px 16px;
  border-radius: 999px;
}

.theme-card .tag.sold-out {
  background: rgba(156, 163, 175, 0.9);
}

.theme-card .info {
  padding: 20px;
}

.theme-card h3 {
  margin: 0 0 8px;
  font-size: 22px;
  color: var(--text);
}

.theme-card .date {
  margin: 0 0 8px;
  color: var(--pink-strong);
  font-size: 13px;
  font-weight: 600;
}

.theme-card .desc {
  margin: 0;
  color: #999;
  font-size: 14px;
  line-height: 1.6;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.product-card {
  background: #fff;
  border-radius: 24px;
  padding: 16px;
  border: 1px solid rgba(255, 209, 220, 0.2);
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(255, 209, 220, 0.25);
}

.product-card .image-box {
  border-radius: 20px;
  overflow: hidden;
  aspect-ratio: 1;
  margin-bottom: 12px;
}

.product-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-card h3 {
  margin: 0 0 4px;
  font-size: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-card .sub {
  margin: 0 0 12px;
  color: #999;
  font-size: 13px;
}

.product-card .row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-card .price {
  color: var(--pink-strong);
  font-size: 20px;
  font-weight: 700;
}

.product-card small {
  color: #d6a300;
  font-size: 13px;
}

.benefit {
  margin-top: 80px;
  padding: 60px 0;
  background: var(--yellow-soft);
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 32px;
}

.benefit-item {
  text-align: center;
}

.benefit-item .icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.benefit-item h4 {
  margin: 0 0 8px;
  font-size: 18px;
}

.benefit-item p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.footer {
  background: #fff;
  padding: 60px 0 30px;
  margin-top: 60px;
}

.footer-top {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 40px;
  margin-bottom: 40px;
}

.brand-col {
  padding-right: 40px;
}

.brand-col .logo {
  font-size: 28px;
  font-weight: 800;
  color: var(--pink-strong);
  margin-bottom: 16px;
  display: block;
}

.brand-col p {
  color: #999;
  font-size: 14px;
  line-height: 1.8;
}

.footer h5 {
  margin: 0 0 20px;
  font-size: 16px;
  font-weight: 600;
}

.footer a {
  display: block;
  color: #999;
  font-size: 14px;
  margin-bottom: 12px;
  transition: color 0.3s;
}

.footer a:hover {
  color: var(--pink-strong);
}

.copyright {
  padding-top: 30px;
  border-top: 1px solid rgba(255, 209, 220, 0.2);
  color: #999;
  font-size: 13px;
}

@media (max-width: 900px) {
  .theme-grid,
  .product-grid,
  .benefit-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-top {
    grid-template-columns: 1fr;
  }
}
</style>