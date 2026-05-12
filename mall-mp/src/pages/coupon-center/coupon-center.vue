<template>
  <view class="page">
    <view class="card hero">
      <text class="h1">领券中心</text>
      <text class="desc">优惠券活动与 mall-frontend 后端接口对接后可在此展示列表。</text>
    </view>
    <view class="card coupon">
      <view class="row">
        <text class="amt">¥10</text>
        <view class="mid">
          <text class="t">满 99 可用</text>
          <text class="d">甜谧新人礼</text>
        </view>
        <up-button size="small" type="primary" shape="circle" text="领取" disabled />
      </view>
    </view>
    <text class="hint">小程序端占位 UI，主题色与 H5 一致（粉 / 米黄背景）。</text>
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
}
.hero {
  padding: 40rpx 32rpx;
  margin-bottom: 24rpx;
}
.h1 {
  font-size: 40rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.desc {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}
.coupon {
  padding: 28rpx 24rpx;
}
.row {
  display: flex;
  align-items: center;
  gap: 24rpx;
}
.amt {
  font-size: 44rpx;
  font-weight: 800;
  color: #ffb6c1;
}
.mid {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.t {
  font-size: 28rpx;
  font-weight: 700;
  color: #4a4a4a;
}
.d {
  font-size: 22rpx;
  color: #888;
}
.hint {
  display: block;
  margin-top: 32rpx;
  font-size: 22rpx;
  color: #aaa;
  text-align: center;
}
</style>
