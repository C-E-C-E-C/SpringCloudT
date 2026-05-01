<template>
  <div class="page-category">
    <header class="top-nav">
      <div class="container nav-inner">
        <div class="left">
          <router-link class="logo" to="/">🍰 甜谧时分</router-link>
          <nav class="links">
            <router-link to="/">首页</router-link>
            <router-link to="/category" class="active">甜品分类</router-link>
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

    <section class="container hero-section">
      <div class="hero-banner">
        <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg" alt="甜品分类" />
        <div class="overlay">
          <h1>探索<br /><span>甜蜜世界</span></h1>
          <p>每一款甜品都有属于它的故事，找到最适合你的那一款</p>
        </div>
      </div>
    </section>

    <section class="container category-section">
      <div class="title-row">
        <h2>全部分类</h2>
        <span class="chip">ALL CATEGORIES</span>
      </div>

      <div class="category-grid">
        <div v-for="category in categories" :key="category.id" class="category-card" @click="selectCategory(category)">
          <div class="image-box">
            <img :src="category.image" :alt="category.name" />
            <div class="mask">
              <span class="count">{{ category.count }}款</span>
            </div>
          </div>
          <div class="info">
            <h3>{{ category.name }}</h3>
            <p>{{ category.description }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="container products-section" v-if="selectedCategory">
      <div class="title-row">
        <h2>{{ selectedCategory.name }}</h2>
        <span class="chip">{{ selectedCategory.count }}款商品</span>
      </div>

      <div class="product-grid">
        <article v-for="item in categoryProducts" :key="item.id" class="product-card">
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
import { ref, computed, onMounted } from 'vue';
import { useCartStore } from '../stores/cart';
import { productApi } from '../api';
import { toDisplayProduct, type DisplayProduct } from '../utils/productMap';

const phImg = 'https://placehold.co/480x360/f8f4f0/5c4033?text=分类';

const cartStore = useCartStore();
const cartCount = computed(() => cartStore.count);
const allProducts = ref<DisplayProduct[]>([]);
const categories = ref<
  { id: number; name: string; description: string; count: number; image: string }[]
>([]);
const selectedCategory = ref<{
  id: number;
  name: string;
  description: string;
  count: number;
  image: string;
} | null>(null);

onMounted(async () => {
  try {
    const [cat, prod] = await Promise.all([
      productApi.categoryPage({ pageNum: 1, pageSize: 200, status: 1 }),
      productApi.productPage({ pageNum: 1, pageSize: 500, status: 1 })
    ]);
    const prods = (prod.records || []).map(toDisplayProduct);
    allProducts.value = prods;
    const rows = (cat.records || []).map((c) => {
      const cnt = prods.filter((p) => p.categoryId === c.id).length;
      return {
        id: c.id,
        name: c.name,
        description: `分类 ID ${c.id} · 精选好货`,
        count: cnt,
        image: phImg
      };
    });
    categories.value = rows;
  } catch (e) {
    console.error('分类页加载失败', e);
  }
});

const categoryProducts = computed(() => {
  if (!selectedCategory.value) {
    return [];
  }
  return allProducts.value.filter((p) => p.categoryId === selectedCategory.value!.id);
});

const selectCategory = (category: {
  id: number;
  name: string;
  description: string;
  count: number;
  image: string;
}) => {
  selectedCategory.value = category;
  window.scrollTo({ top: 500, behavior: 'smooth' });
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

.category-section,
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

.category-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.category-card {
  background: #fff;
  border-radius: 28px;
  overflow: hidden;
  border: 1px solid rgba(255, 209, 220, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(255, 209, 220, 0.3);
}

.category-card .image-box {
  position: relative;
  height: 240px;
  overflow: hidden;
}

.category-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.category-card:hover img {
  transform: scale(1.05);
}

.category-card .mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(0deg, rgba(0, 0, 0, 0.3), transparent);
  display: flex;
  align-items: flex-end;
  padding: 20px;
}

.category-card .count {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  padding: 6px 16px;
  border-radius: 999px;
}

.category-card .info {
  padding: 20px;
}

.category-card h3 {
  margin: 0 0 8px;
  font-size: 22px;
  color: var(--text);
}

.category-card p {
  margin: 0;
  color: #999;
  font-size: 14px;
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
  margin-top: 80px;
}

.footer-top {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 40px;
  margin-bottom: 40px;
}

.footer .logo {
  font-size: 28px;
  font-weight: 800;
  color: var(--pink-strong);
  margin-bottom: 16px;
}

.brand-col p {
  color: #999;
  font-size: 14px;
  line-height: 1.6;
}

.footer h5 {
  margin: 0 0 16px;
  font-size: 16px;
}

.footer a {
  display: block;
  color: #999;
  font-size: 14px;
  margin-bottom: 12px;
  transition: color 0.3s ease;
}

.footer a:hover {
  color: var(--pink-strong);
}

.copyright {
  text-align: center;
  color: #ccc;
  font-size: 13px;
  padding-top: 30px;
  border-top: 1px solid rgba(255, 209, 220, 0.2);
}

@media (max-width: 1024px) {
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .benefit-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .category-grid {
    grid-template-columns: 1fr;
  }

  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-top {
    grid-template-columns: 1fr;
    gap: 30px;
  }

  .nav-inner {
    flex-direction: column;
    height: auto;
    padding: 16px 0;
  }

  .left {
    flex-direction: column;
    gap: 16px;
  }
}
</style>
