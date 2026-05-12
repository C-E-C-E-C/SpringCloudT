<template>
  <view class="page">
    <view v-if="loading" class="tip">加载中…</view>
    <view v-else-if="detail" class="body">
      <swiper class="swiper" circular indicator-dots>
        <swiper-item v-for="(img, i) in detail.thumbs" :key="i">
          <image class="slide" mode="aspectFill" :src="img" />
        </swiper-item>
      </swiper>
      <view class="info card">
        <text class="name">{{ detail.title }}</text>
        <view class="price-row">
          <text class="price">¥{{ detail.price }}</text>
          <text class="origin">¥{{ detail.origin }}</text>
        </view>
        <text class="stock">库存 {{ detail.stock }}</text>
        <text class="desc">{{ detail.desc }}</text>
      </view>
      <view class="bar">
        <up-button type="primary" shape="circle" text="加入购物车" @click="addCart" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { onLoad } from "@dcloudio/uni-app";
import { ref } from "vue";
import { productService } from "@/services/product.service";
import { toDetailProduct } from "@/utils/productMap";
import { useCartStore } from "@/store/cart";

const loading = ref(true);
const detail = ref<ReturnType<typeof toDetailProduct> | null>(null);
const cart = useCartStore();

onLoad((q) => {
  const raw = q?.id;
  const id = raw != null && raw !== "" ? Number(raw) : 0;
  if (!id) {
    loading.value = false;
    return;
  }
  load(id);
});

async function load(id: number) {
  loading.value = true;
  try {
    const p = await productService.productDetail(id);
    detail.value = toDetailProduct(p);
  } catch {
    uni.showToast({ title: "商品加载失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}

async function addCart() {
  const d = detail.value;
  if (!d) return;
  const price = parseFloat(d.price);
  try {
    await cart.addToCartItem({
      id: d.id,
      title: d.title,
      price: Number.isNaN(price) ? 0 : price,
      image: d.mainImage,
      quantity: 1,
      spec: d.desc?.slice(0, 40),
    });
    uni.showToast({ title: "已加入购物车", icon: "success" });
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "加入失败", icon: "none" });
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding-bottom: 160rpx;
  box-sizing: border-box;
}
.tip {
  text-align: center;
  padding: 80rpx;
  color: #999;
}
.swiper {
  height: 560rpx;
  width: 100%;
}
.slide {
  width: 100%;
  height: 560rpx;
  background: #f5f5f5;
}
.card {
  margin: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 28rpx;
}
.name {
  font-size: 34rpx;
  font-weight: 800;
  color: #4a4a4a;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 16rpx;
  margin-top: 16rpx;
}
.price {
  font-size: 40rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.origin {
  font-size: 24rpx;
  color: #bbb;
  text-decoration: line-through;
}
.stock {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #888;
}
.desc {
  display: block;
  margin-top: 20rpx;
  font-size: 26rpx;
  color: #5f6368;
  line-height: 1.6;
}
.bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 24rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
  background: rgba(255, 254, 248, 0.96);
  border-top: 1rpx solid rgba(255, 209, 220, 0.3);
}
</style>
