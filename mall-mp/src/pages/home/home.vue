<template>
  <view class="page-home">
    <view class="search-row" @click="goAllProducts">
      <up-search
        v-model="keyword"
        placeholder="搜索治愈系甜点..."
        :show-action="false"
        shape="round"
        bg-color="#fff8e1"
        :input-style="{ color: '#4a4a4a' }"
        disabled
      />
    </view>

    <view class="hero card">
      <image class="hero-img" mode="aspectFill" :src="heroImg" />
      <view class="hero-overlay">
        <up-tag text="2026 春季限定 · 樱花季" type="warning" plain shape="circle" />
        <text class="hero-title">一口咬下\n<text class="accent">春天的治愈力</text></text>
        <text class="hero-desc">精选日本宇治抹茶与特级晚樱，45 分钟同城即达。</text>
        <view class="hero-actions">
          <up-button
            type="primary"
            shape="circle"
            text="立即选购"
            :custom-style="btnPrimaryStyle"
            @click="goAllProducts"
          />
          <up-button
            plain
            shape="circle"
            text="限定专题"
            :custom-style="btnPlainStyle"
            @click="goTheme"
          />
        </view>
      </view>
    </view>

    <view class="city-bar card row-between">
      <text><text class="strong">当前配送至：</text>云南省 曲靖市 麒麟区</text>
      <text>今日最快 <text class="accent strong">45 分钟</text> 送达</text>
    </view>

    <view class="section">
      <view class="title-row">
        <text class="h2">按场景挑选</text>
        <text class="sub">总有一款甜蜜，懂你的每一个瞬间</text>
      </view>
      <view class="scene-grid">
        <view v-for="s in scenes" :key="s.title" class="scene-item" @click="goAllProducts">
          <image class="scene-img" mode="aspectFill" :src="s.image" />
          <view class="scene-mask">
            <text class="scene-en">{{ s.en }}</text>
            <text class="scene-t">{{ s.title }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="title-row inline">
        <text class="h2">口碑必买</text>
        <up-tag text="HOT LIST" type="error" plain shape="circle" size="mini" />
      </view>
      <view v-if="loading" class="loading-tip">加载中…</view>
      <view v-if="!loading" class="product-grid">
        <view v-for="item in products" :key="item.id" class="product-card card" @click="goDetail(item.id)">
          <image class="p-img" mode="aspectFill" :src="item.image" />
          <text class="p-title">{{ item.title }}</text>
          <text class="p-sub">{{ item.sub }}</text>
          <view class="p-row">
            <text class="price">¥{{ item.price }}</text>
            <text class="rate">⭐ {{ item.rate }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="benefit">
      <view v-for="b in benefits" :key="b.title" class="benefit-item">
        <text class="b-icon">{{ b.icon }}</text>
        <text class="b-t">{{ b.title }}</text>
        <text class="b-d">{{ b.text }}</text>
      </view>
    </view>

    <view class="footer-mini">
      <text>© 2026 甜谧时分 Sweet Moments</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { productApi } from "@/api";
import { toDisplayProduct, type DisplayProduct } from "@/utils/productMap";

const keyword = ref("");
const loading = ref(true);
const products = ref<DisplayProduct[]>([]);

const heroImg =
  "https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg";



const scenes = [
  {
    title: "生日惊喜",
    en: "BIRTHDAY",
    image: "https://modao.cc/agent-py/media/generated_images/2026-04-01/ca225cc290c94f9a9babfacddcb42f21.jpg",
  },
  {
    title: "午后茶歇",
    en: "AFTERNOON TEA",
    image: "https://modao.cc/agent-py/media/generated_images/2026-04-01/cf1ab0376ffa4c6b9ebbb67724f6d985.jpg",
  },
  {
    title: "约会必备",
    en: "ROMANCE",
    image: "https://modao.cc/agent-py/media/generated_images/2026-04-01/394be45394764308b7f5e314f8b0ffcf.jpg",
  },
  {
    title: "独处时刻",
    en: "SELF-REWARD",
    image: "https://modao.cc/agent-py/media/generated_images/2026-04-01/1bc304a559764692b64695b14dcd252d.jpg",
  },
];

const benefits = [
  { icon: "🧊", title: "全程冷链", text: "0-4℃ 恒温配送" },
  { icon: "🌿", title: "天然食材", text: "动物奶油，0 反式脂肪酸" },
  { icon: "👩‍🍳", title: "当日现做", text: "拒绝隔夜" },
  { icon: "⚡", title: "极速达", text: "同城最快 45 分钟" },
];

const btnPrimaryStyle = {
  background: "#ffd1dc",
  color: "#fff",
  boxShadow: "0 8rpx 24rpx rgba(255, 182, 193, 0.45)",
  border: "none",
};

const btnPlainStyle = {
  background: "#fff",
  color: "#777",
  border: "1rpx solid rgba(255, 209, 220, 0.5)",
};

onMounted(async () => {
  loading.value = true;
  try {
    const page = await productApi.productPage({ pageNum: 1, pageSize: 8, status: 1 });
    products.value = (page.records || []).map(toDisplayProduct);
  } catch {
    uni.showToast({ title: "商品加载失败，请检查网关", icon: "none" });
  } finally {
    loading.value = false;
  }
});

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/product-detail/product-detail?id=${id}` });
}

function goAllProducts() {
  uni.navigateTo({ url: "/pages/all-products/all-products" });
}

function goTheme() {
  uni.navigateTo({ url: "/pages/theme/theme" });
}
</script>

<style lang="scss" scoped>
.accent {
  color: #ffb6c1;
}
.strong {
  font-weight: 700;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
}
.page-home {
  padding: 24rpx;
  padding-bottom: 48rpx;
  min-height: 100vh;
  box-sizing: border-box;
  background: #fffef8;
}
.search-row {
  margin-bottom: 20rpx;
}
.hero {
  position: relative;
  overflow: hidden;
  min-height: 360rpx;
}
.hero-img {
  width: 100%;
  height: 360rpx;
  display: block;
}
.hero-overlay {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  top: 0;
  padding: 40rpx 32rpx;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.75), rgba(255, 255, 255, 0.15));
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12rpx;
}
.hero-title {
  font-size: 44rpx;
  font-weight: 800;
  color: #4a4a4a;
  line-height: 1.2;
  white-space: pre-line;
}
.hero-desc {
  font-size: 24rpx;
  color: #5f6368;
  max-width: 90%;
}
.hero-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 8rpx;
}
.city-bar {
  margin-top: 24rpx;
  padding: 24rpx;
  font-size: 24rpx;
  color: #4a4a4a;
}
.row-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
}
.section {
  margin-top: 40rpx;
}
.title-row {
  margin-bottom: 20rpx;
}
.title-row.inline {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.h2 {
  font-size: 34rpx;
  font-weight: 800;
  color: #4a4a4a;
  display: block;
}
.sub {
  font-size: 22rpx;
  color: #888;
  margin-top: 8rpx;
  display: block;
}
.scene-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}
.scene-item {
  position: relative;
  border-radius: 20rpx;
  overflow: hidden;
  height: 200rpx;
}
.scene-img {
  width: 100%;
  height: 100%;
}
.scene-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent, rgba(0, 0, 0, 0.45));
  padding: 16rpx;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}
.scene-en {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.85);
}
.scene-t {
  font-size: 28rpx;
  font-weight: 700;
  color: #fff;
}
.product-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}
.product-card {
  padding: 16rpx;
  overflow: hidden;
}
.p-img {
  width: 100%;
  height: 280rpx;
  border-radius: 16rpx;
  background: #f5f5f5;
}
.p-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #4a4a4a;
  margin-top: 12rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.p-sub {
  font-size: 22rpx;
  color: #888;
  margin-top: 6rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.p-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}
.price {
  font-size: 30rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.rate {
  font-size: 22rpx;
  color: #999;
}
.benefit {
  margin-top: 40rpx;
  padding: 32rpx 24rpx;
  background: linear-gradient(180deg, rgba(255, 209, 220, 0.25), transparent);
  border-radius: 24rpx;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24rpx;
}
.benefit-item {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}
.b-icon {
  font-size: 36rpx;
}
.b-t {
  font-size: 26rpx;
  font-weight: 700;
  color: #4a4a4a;
}
.b-d {
  font-size: 22rpx;
  color: #777;
}
.footer-mini {
  text-align: center;
  padding: 40rpx 0 20rpx;
  font-size: 22rpx;
  color: #bbb;
}
.loading-tip {
  text-align: center;
  padding: 40rpx;
  color: #999;
  font-size: 26rpx;
}
</style>
