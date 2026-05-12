<template>
  <view class="page">
    <image class="banner" mode="aspectFill" :src="banner" />
    <view class="section">
      <text class="h2">当季限定</text>
      <text class="sub">季节限定 · 与 mall-frontend 专题页风格一致</text>
      <view class="card block">
        <text class="p">每一季的限定，都是我们对美好时光的致敬。可在 H5 端查看完整专题与商品关联。</text>
        <up-button type="primary" shape="circle" text="去全部甜品" @click="goAll" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
const banner =
  "https://modao.cc/agent-py/media/generated_images/2026-04-01/f187402d29b0485e8fcd0e5eed1a6c9f.jpg";

function goAll() {
  uni.navigateTo({ url: "/pages/all-products/all-products" });
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
}
.banner {
  width: 100%;
  height: 320rpx;
  display: block;
}
.section {
  padding: 32rpx 24rpx;
}
.h2 {
  font-size: 36rpx;
  font-weight: 800;
  color: #4a4a4a;
}
.sub {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #888;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
}
.block {
  margin-top: 24rpx;
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.p {
  font-size: 28rpx;
  color: #5f6368;
  line-height: 1.6;
}
</style>
