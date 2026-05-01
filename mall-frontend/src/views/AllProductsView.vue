<template>
  <div class="page-all-products">
    <header class="top-nav">
      <div class="container nav-inner">
        <div class="left">
          <router-link class="logo" to="/">🍰 甜谧时分</router-link>
          <nav class="links">
            <router-link to="/">首页</router-link>
            <router-link to="/category">甜品分类</router-link>
            <router-link to="/all-products" class="active">全部甜品</router-link>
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
        <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg" alt="全部甜品" />
        <div class="overlay">
          <h1>全部<br /><span>甜蜜精选</span></h1>
          <p>汇聚所有精致甜品，每一款都是用心之作，总有一款适合你</p>
        </div>
      </div>
    </section>

    <section class="container filter-section">
      <div class="filter-bar">
        <div class="filter-group">
          <span class="filter-label">分类筛选：</span>
          <button 
            v-for="cat in categories" 
            :key="cat.id" 
            class="filter-btn"
            :class="{ active: selectedCategory === cat.id }"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </button>
          <button 
            class="filter-btn"
            :class="{ active: selectedCategory === null }"
            @click="selectCategory(null)"
          >
            全部
          </button>
        </div>
        <div class="filter-group">
          <span class="filter-label">排序方式：</span>
          <button 
            v-for="sort in sortOptions" 
            :key="sort.value" 
            class="filter-btn"
            :class="{ active: sortBy === sort.value }"
            @click="sortBy = sort.value"
          >
            {{ sort.label }}
          </button>
        </div>
      </div>
    </section>

    <section class="container products-section">
      <div class="title-row">
        <h2>全部甜品</h2>
        <span class="chip">{{ filteredProducts.length }}款商品</span>
      </div>

      <div class="product-grid">
        <article v-for="item in filteredProducts" :key="item.id" class="product-card">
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

const cartStore = useCartStore();
const cartCount = computed(() => cartStore.count);
const listLoading = ref(true);

const categories = ref<{ id: number; name: string }[]>([]);
const allProducts = ref<DisplayProduct[]>([]);

onMounted(async () => {
  try {
    const [cat, prod] = await Promise.all([
      productApi.categoryPage({ pageNum: 1, pageSize: 200, status: 1 }),
      productApi.productPage({ pageNum: 1, pageSize: 500, status: 1 })
    ]);
    categories.value = (cat.records || []).map((c) => ({ id: c.id, name: c.name }));
    allProducts.value = (prod.records || []).map(toDisplayProduct);
  } catch (e) {
    console.error('加载分类/商品失败，请检查网关(8080)', e);
  } finally {
    listLoading.value = false;
  }
});

const sortOptions = [
  { label: '综合排序', value: 'default' },
  { label: '价格从低到高', value: 'price_asc' },
  { label: '价格从高到低', value: 'price_desc' },
  { label: '评分最高', value: 'rate_desc' }
];

const selectedCategory = ref<number | null>(null);
const sortBy = ref('default');

const filteredProducts = computed(() => {
  let list = [...allProducts.value];
  if (selectedCategory.value !== null) {
    list = list.filter((p) => p.categoryId === selectedCategory.value);
  }
  if (sortBy.value === 'price_asc') {
    list.sort((a, b) => parseFloat(a.price) - parseFloat(b.price));
  } else if (sortBy.value === 'price_desc') {
    list.sort((a, b) => parseFloat(b.price) - parseFloat(a.price));
  } else if (sortBy.value === 'rate_desc') {
    list.sort((a, b) => parseFloat(b.rate) - parseFloat(a.rate));
  }
  return list;
});

const selectCategory = (categoryId: number | null) => {
  selectedCategory.value = categoryId;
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

.filter-section {
  margin-top: 40px;
  padding: 24px;
  background: #fff;
  border-radius: 24px;
  border: 1px solid rgba(255, 209, 220, 0.2);
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 32px;
  justify-content: space-between;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-label {
  font-weight: 600;
  color: var(--text);
}

.filter-btn {
  padding: 8px 20px;
  border-radius: 999px;
  border: 1px solid rgba(255, 209, 220, 0.3);
  background: #fff;
  color: var(--text);
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.filter-btn:hover {
  background: var(--pink-main);
  color: #fff;
  border-color: var(--pink-main);
}

.filter-btn.active {
  background: var(--pink-main);
  color: #fff;
  border-color: var(--pink-main);
}

.products-section {
  margin-top: 40px;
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
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .benefit-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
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

  .filter-bar {
    flex-direction: column;
    gap: 16px;
  }
}
</style>
