<template>
  <view class="page">
    <view class="card">
      <text class="h2">我的收藏</text>
      <text class="p">与 mall-frontend 一致，待收藏接口接入后可展示商品卡片列表。</text>
      <up-empty mode="favor" text="暂无收藏" />
    </view>
  </view>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  box-sizing: border-box;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 32rpx;
}
.h2 {
  font-size: 34rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.p {
  display: block;
  margin: 16rpx 0 32rpx;
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}
</style>
