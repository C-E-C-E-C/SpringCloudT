<template>
  <div class="user-center">
    <header class="top-nav">
      <div class="container nav-inner">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <div class="right-links">
          <router-link to="/">首页</router-link>
          <router-link to="/checkout">🛒</router-link>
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
          <router-link to="/user-center" class="active">个人概览</router-link>
          <router-link to="/my-orders">我的订单</router-link>
          <router-link to="/coupon-center">优惠券包</router-link>
          <router-link to="/my-favorites">我的收藏</router-link>
          <router-link to="/address-manage">地址管理</router-link>
          <a href="#">客服中心</a>
          <a href="#">账号设置</a>
        </nav>
      </aside>

      <section class="main">
        <div class="vip-card">
          <div>
            <span class="chip">GOLDEN MEMBER</span>
            <h2>甜谧黑金卡</h2>
            <p>再消费 ¥152.00 升级至顶级 V4 会员，享免费配送权益</p>
          </div>
          <div class="score">12,480<div>年度甜蜜值</div></div>
        </div>

        <div class="card block">
          <div class="block-head">
            <h3>我的订单</h3>
            <router-link to="/my-orders">查看全部订单 ></router-link>
          </div>
          <div class="order-status">
            <div v-for="item in status" :key="item.title">
              <div class="icon">{{ item.icon }}</div>
              <span>{{ item.title }}</span>
            </div>
          </div>
        </div>

        <div class="grid-two">
          <div class="card block">
            <h3>专属礼遇</h3>
            <div class="reward" v-for="r in rewards" :key="r.title">
              <div>
                <strong>{{ r.title }}</strong>
                <p>{{ r.desc }}</p>
              </div>
              <button>{{ r.action }}</button>
            </div>
          </div>
          <div class="card block">
            <h3>年度甜蜜报告</h3>
            <div class="chart-placeholder">你今年已经品尝了 24 种不同的治愈滋味</div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
const status = [
  { icon: '💳', title: '待付款' },
  { icon: '📦', title: '待制作' },
  { icon: '🛵', title: '配送中' },
  { icon: '⭐', title: '待评价' },
  { icon: '🔁', title: '退换/售后' }
];

const rewards = [
  { title: '生日礼包已就绪', desc: '距离您的生日还有5天', action: '领取' },
  { title: '新品抢鲜尝', desc: '樱花提拉米苏 0元购', action: '已领' }
];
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
.menu,
.block {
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

.vip-card {
  border-radius: 30px;
  padding: 26px;
  color: #fff;
  background: linear-gradient(135deg, #ffd1dc, #ffb6c1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vip-card h2 {
  margin: 10px 0;
}

.vip-card p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
}

.score {
  font-size: 36px;
  font-weight: 800;
}

.score div {
  font-size: 12px;
  font-weight: 400;
}

.block {
  margin-top: 14px;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.block-head a {
  color: #9f9f9f;
  font-size: 12px;
}

.order-status {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
}

.order-status > div {
  text-align: center;
}

.icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: var(--yellow-soft);
  margin: 0 auto 6px;
  display: grid;
  place-items: center;
}

.order-status span {
  font-size: 12px;
  color: #8f8f8f;
}

.grid-two {
  margin-top: 14px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.reward {
  margin-top: 10px;
  border-radius: 12px;
  background: #f8f8f8;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.reward strong {
  font-size: 14px;
}

.reward p {
  margin: 3px 0 0;
  color: #9f9f9f;
  font-size: 12px;
}

.reward button {
  border: 0;
  background: transparent;
  color: var(--pink-strong);
  font-weight: 700;
}

.chart-placeholder {
  margin-top: 12px;
  border-radius: 14px;
  height: 180px;
  background: linear-gradient(180deg, #fff8e1, #fff);
  color: #9f9f9f;
  display: grid;
  place-items: center;
  text-align: center;
  padding: 14px;
}

@media (max-width: 1100px) {
  .body,
  .grid-two,
  .order-status {
    grid-template-columns: 1fr;
  }
}
</style>
