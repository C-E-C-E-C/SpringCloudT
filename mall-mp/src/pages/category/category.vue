<template>
  <view class="page">
    <view v-if="loading" class="tip">加载中…</view>
    <view v-else class="list">
      <view
        v-for="c in categories"
        :key="c.id"
        class="item card"
        @click="goProducts(c.id)"
      >
        <text class="name">{{ c.name }}</text>
        <text class="arrow">›</text>
      </view>
    </view>
    <up-empty v-if="!loading && categories.length === 0" mode="data" text="暂无分类" />
  </view>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { productService } from "@/services/product.service";
import type { ProductCategoryApi } from "@/types";

const loading = ref(true);
const categories = ref<ProductCategoryApi[]>([]);

onMounted(async () => {
  try {
    const page = await productService.categoryPage({ pageNum: 1, pageSize: 100, status: 1 });
    categories.value = page.records || [];
  } catch {
    uni.showToast({ title: "分类加载失败", icon: "none" });
  } finally {
    loading.value = false;
  }
});

function goProducts(categoryId: number) {
  uni.navigateTo({
    url: `/pages/all-products/all-products?categoryId=${categoryId}`,
  });
}
</script>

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
.list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 32rpx;
}
.name {
  font-size: 30rpx;
  font-weight: 700;
  color: #4a4a4a;
}
.arrow {
  font-size: 40rpx;
  color: #ffb6c1;
}
.tip {
  text-align: center;
  padding: 40rpx;
  color: #999;
}
</style>
