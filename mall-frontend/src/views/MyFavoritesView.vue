<template>
  <div class="page-favorites">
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
          <router-link to="/my-orders">我的订单</router-link>
          <router-link to="/coupon-center">优惠券包</router-link>
          <router-link to="/my-favorites" class="active">我的收藏</router-link>
          <router-link to="/address-manage">地址管理</router-link>
          <a href="#">客服中心</a>
          <a href="#">账号设置</a>
        </nav>
      </aside>

      <section class="main">
        <div class="card">
          <div class="title-row">
            <h2>我的收藏</h2>
            <span class="chip">{{ favorites.length }}件商品</span>
          </div>

          <div class="favorites-grid" v-if="favorites.length > 0">
            <article v-for="item in favorites" :key="item.id" class="fav-card">
              <div class="image-box">
                <router-link :to="`/detail/${item.id}`">
                  <img :src="item.image" :alt="item.title" />
                </router-link>
                <button class="remove-btn" @click="removeFavorite(item.id)">✕</button>
              </div>
              <div class="info">
                <router-link :to="`/detail/${item.id}`"><h3>{{ item.title }}</h3></router-link>
                <p class="sub">{{ item.sub }}</p>
                <div class="row">
                  <strong class="price">¥{{ item.price }}</strong>
                  <small>⭐ {{ item.rate }}</small>
                </div>
                <div class="actions">
                  <button class="btn primary" @click="addToCart(item.id)">加入购物车</button>
                </div>
              </div>
            </article>
          </div>

          <div class="empty" v-else>
            <div class="empty-icon">💝</div>
            <p>还没有收藏任何商品</p>
            <router-link to="/" class="btn primary">去逛逛</router-link>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

const favorites = ref([
  {
    id: 1,
    title: '草莓雪域提拉米苏',
    sub: '宇治抹茶 / 6英寸',
    price: '188.00',
    rate: '4.9',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/548b040070264c09b48461fbf5785360.jpg'
  },
  {
    id: 2,
    title: '初夏海盐柠檬塔',
    sub: '清爽酸甜 / 4件装',
    price: '89.00',
    rate: '4.8',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/37ecfebf99bd4bc985280707af44dd49.jpg'
  },
  {
    id: 3,
    title: '榛果黑巧慕斯',
    sub: '浓醇黑巧 / 6英寸',
    price: '218.00',
    rate: '5.0',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/af01bef0cc7142388af8798ba5668941.jpg'
  },
  {
    id: 4,
    title: '法式莫兰迪马卡龙礼盒',
    sub: '礼盒装 / 12枚',
    price: '158.00',
    rate: '4.7',
    image: 'https://modao.cc/agent-py/media/generated_images/2026-04-01/b6356dfb0abb42b3ad312bc51921db90.jpg'
  }
]);

const removeFavorite = (id: number) => {
  favorites.value = favorites.value.filter(item => item.id !== id);
};

const addToCart = (id: number) => {
  console.log('添加到购物车', id);
  // TODO: 调用添加到购物车API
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

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  padding: 18px;
}

.fav-card {
  background: #fff;
  border-radius: 24px;
  padding: 16px;
  border: 1px solid rgba(255, 209, 220, 0.2);
  transition: all 0.3s ease;
}

.fav-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(255, 209, 220, 0.25);
}

.image-box {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  aspect-ratio: 1;
  margin-bottom: 12px;
}

.image-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.image-box:hover img {
  transform: scale(1.05);
}

.remove-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 0;
  background: rgba(255, 255, 255, 0.9);
  color: #999;
  cursor: pointer;
  display: grid;
  place-items: center;
  transition: all 0.3s ease;
}

.remove-btn:hover {
  background: #fff;
  color: var(--pink-strong);
  transform: rotate(90deg);
}

.info h3 {
  margin: 0 0 4px;
  font-size: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sub {
  margin: 0 0 12px;
  color: #999;
  font-size: 13px;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.price {
  color: var(--pink-strong);
  font-size: 20px;
  font-weight: 700;
}

small {
  color: #d6a300;
  font-size: 13px;
}

.actions {
  display: flex;
  gap: 10px;
}

.btn {
  flex: 1;
  padding: 10px;
  border: 1px solid rgba(255, 209, 220, 0.4);
  border-radius: 999px;
  background: #fff;
  color: #666;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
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

.empty {
  padding: 80px 20px;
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
  .favorites-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .body {
    grid-template-columns: 1fr;
  }

  .favorites-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
