<template>
  <div class="page-coupon">
    <header class="top-nav">
      <div class="container nav-inner">
        <div class="left">
          <router-link class="logo" to="/">🍰 甜谧时分</router-link>
          <nav class="links">
            <router-link to="/">首页</router-link>
            <router-link to="/category">甜品分类</router-link>
            <router-link to="/theme">限定专题</router-link>
            <router-link to="/coupon-center" class="active">领券中心</router-link>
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
        <img src="https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg" alt="领券中心" />
        <div class="overlay">
          <span class="chip">COUPON CENTER</span>
          <h1>领券中心<br /><span>超值优惠 · 甜蜜加倍</span></h1>
          <p>精选优惠券，让每一份甜蜜都更加超值</p>
        </div>
      </div>
    </section>

    <section class="container coupon-section">
      <div class="title-row">
        <h2>限时优惠券</h2>
        <span class="chip">LIMITED TIME</span>
      </div>

      <div class="coupon-grid">
        <div v-for="coupon in limitedCoupons" :key="coupon.id" class="coupon-card">
          <div class="coupon-left">
            <div class="amount">
              <span class="symbol">¥</span>
              <span class="number">{{ coupon.amount }}</span>
            </div>
            <div class="condition">{{ coupon.condition }}</div>
          </div>
          <div class="coupon-right">
            <h3>{{ coupon.title }}</h3>
            <p class="time">{{ coupon.time }}</p>
            <p class="progress">已领 {{ coupon.received }}%</p>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: coupon.received + '%' }"></div>
            </div>
            <button class="claim-btn" @click="claimCoupon(coupon)" :disabled="coupon.claimed">
              {{ coupon.claimed ? '已领取' : '立即领取' }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <section class="container coupon-section">
      <div class="title-row">
        <h2>新人专享</h2>
        <span class="chip">NEW USER</span>
      </div>

      <div class="coupon-grid">
        <div v-for="coupon in newCoupons" :key="coupon.id" class="coupon-card new-user">
          <div class="coupon-left">
            <div class="amount">
              <span class="symbol">¥</span>
              <span class="number">{{ coupon.amount }}</span>
            </div>
            <div class="condition">{{ coupon.condition }}</div>
          </div>
          <div class="coupon-right">
            <h3>{{ coupon.title }}</h3>
            <p class="time">{{ coupon.time }}</p>
            <p class="desc">{{ coupon.description }}</p>
            <button class="claim-btn" @click="claimCoupon(coupon)" :disabled="coupon.claimed">
              {{ coupon.claimed ? '已领取' : '立即领取' }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <section class="container coupon-section">
      <div class="title-row">
        <h2>会员专享</h2>
        <span class="chip">VIP ONLY</span>
      </div>

      <div class="coupon-grid">
        <div v-for="coupon in vipCoupons" :key="coupon.id" class="coupon-card vip">
          <div class="coupon-left">
            <div class="amount">
              <span class="symbol">¥</span>
              <span class="number">{{ coupon.amount }}</span>
            </div>
            <div class="condition">{{ coupon.condition }}</div>
          </div>
          <div class="coupon-right">
            <h3>{{ coupon.title }}</h3>
            <p class="time">{{ coupon.time }}</p>
            <p class="desc">{{ coupon.description }}</p>
            <button class="claim-btn" @click="claimCoupon(coupon)" :disabled="coupon.claimed">
              {{ coupon.claimed ? '已领取' : '立即领取' }}
            </button>
          </div>
        </div>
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
import { toastSuccess } from '../utils/feedback';

const cartStore = useCartStore();
const cartCount = computed(() => cartStore.count);

const limitedCoupons = ref([
  {
    id: 1,
    title: '新人首单立减',
    amount: '50',
    condition: '满199可用',
    time: '有效期至 2026.06.30',
    received: 78,
    claimed: false
  },
  {
    id: 2,
    title: '周末专享券',
    amount: '30',
    condition: '满129可用',
    time: '有效期至 2026.05.31',
    received: 65,
    claimed: false
  },
  {
    id: 3,
    title: '下午茶时光',
    amount: '20',
    condition: '满99可用',
    time: '有效期至 2026.04.30',
    received: 92,
    claimed: false
  }
]);

const newCoupons = ref([
  {
    id: 4,
    title: '新人礼包',
    amount: '100',
    condition: '满299可用',
    time: '领取后7天内有效',
    description: '新用户专享，仅限首单使用',
    claimed: false
  },
  {
    id: 5,
    title: '尝鲜体验券',
    amount: '30',
    condition: '无门槛',
    time: '领取后3天内有效',
    description: '新用户专享，全场通用',
    claimed: false
  }
]);

const vipCoupons = ref([
  {
    id: 6,
    title: 'VIP专属券',
    amount: '80',
    condition: '满399可用',
    time: '有效期至 2026.12.31',
    description: '仅限VIP会员使用',
    claimed: false
  },
  {
    id: 7,
    title: '生日特权券',
    amount: '150',
    condition: '满499可用',
    time: '生日当月有效',
    description: 'VIP会员生日月专享',
    claimed: false
  },
  {
    id: 8,
    title: '周年庆券',
    amount: '200',
    condition: '满599可用',
    time: '有效期至 2026.06.30',
    description: 'VIP会员专享',
    claimed: false
  }
]);

const claimCoupon = (coupon: { claimed: boolean; title: string }) => {
  coupon.claimed = true;
  toastSuccess(`已领取优惠券：${coupon.title}`);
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

.coupon-section {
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

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.coupon-card {
  background: #fff;
  border-radius: 20px;
  padding: 24px;
  border: 1px solid rgba(255, 209, 220, 0.2);
  display: flex;
  gap: 20px;
  position: relative;
  transition: all 0.3s ease;
}

.coupon-card::before {
  content: '';
  position: absolute;
  left: 140px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: repeating-linear-gradient(
    to bottom,
    rgba(255, 209, 220, 0.2),
    rgba(255, 209, 220, 0.2) 8px,
    transparent 8px,
    transparent 16px
  );
}

.coupon-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(255, 209, 220, 0.25);
}

.coupon-card.new-user {
  background: linear-gradient(135deg, #fff 0%, rgba(255, 209, 220, 0.1) 100%);
}

.coupon-card.vip {
  background: linear-gradient(135deg, #fff 0%, rgba(255, 215, 0, 0.1) 100%);
  border-color: rgba(255, 215, 0, 0.3);
}

.coupon-left {
  flex-shrink: 0;
  width: 120px;
  text-align: center;
  padding-right: 20px;
}

.amount {
  color: var(--pink-strong);
  margin-bottom: 8px;
}

.amount .symbol {
  font-size: 20px;
  font-weight: 700;
}

.amount .number {
  font-size: 48px;
  font-weight: 800;
  line-height: 1;
}

.condition {
  color: #999;
  font-size: 13px;
}

.coupon-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.coupon-right h3 {
  margin: 0;
  font-size: 18px;
  color: var(--text);
}

.coupon-right .time {
  margin: 0;
  color: #999;
  font-size: 13px;
}

.coupon-right .desc {
  margin: 0;
  color: #666;
  font-size: 13px;
}

.coupon-right .progress {
  margin: 0;
  color: #d6a300;
  font-size: 12px;
}

.progress-bar {
  width: 100%;
  height: 6px;
  background: rgba(255, 209, 220, 0.2);
  border-radius: 3px;
  overflow: hidden;
  margin: 4px 0;
}

.progress-fill {
  height: 100%;
  background: var(--pink-strong);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.claim-btn {
  margin-top: 8px;
  padding: 10px 24px;
  background: var(--pink-main);
  color: #fff;
  border: 0;
  border-radius: 999px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  align-self: flex-start;
}

.claim-btn:hover:not(:disabled) {
  background: var(--pink-strong);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 182, 193, 0.4);
}

.claim-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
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
  .coupon-grid,
  .benefit-grid {
    grid-template-columns: 1fr;
  }

  .footer-top {
    grid-template-columns: 1fr;
  }
}
</style>