<template>
  <view class="page">
    <view class="search-row">
      <up-search
        v-model="keyword"
        placeholder="搜索商品"
        :show-action="true"
        action-text="搜索"
        shape="round"
        bg-color="#fff8e1"
        @search="load"
        @custom="load"
      />
    </view>
    <view v-if="loading" class="tip">加载中…</view>
    <view v-else class="grid">
      <view v-for="p in list" :key="p.id" class="card" @click="goDetail(p.id)">
        <image class="img" mode="aspectFill" :src="p.image" />
        <text class="t">{{ p.title }}</text>
        <text class="sub">{{ p.sub }}</text>
        <text class="price">¥{{ p.price }}</text>
      </view>
    </view>
    <up-empty v-if="!loading && list.length === 0" mode="list" text="暂无商品" />
  </view>
</template>

<script setup lang="ts">
import { onLoad } from "@dcloudio/uni-app";
import { ref } from "vue";
import { productService } from "@/services/product.service";
import { toDisplayProduct, type DisplayProduct } from "@/utils/productMap";

const keyword = ref("");
const loading = ref(false);
const list = ref<DisplayProduct[]>([]);
const categoryId = ref<number | undefined>(undefined);

onLoad((q) => {
  if (q?.categoryId != null) {
    categoryId.value = Number(q.categoryId);
  }
  load();
});

async function load() {
  loading.value = true;
  try {
    const page = await productService.productPage({
      pageNum: 1,
      pageSize: 50,
      status: 1,
      name: keyword.value.trim() || undefined,
      categoryId: categoryId.value,
    });
    list.value = (page.records || []).map(toDisplayProduct);
  } catch {
    uni.showToast({ title: "加载失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}

function goDetail(id: number) {
  uni.navigateTo({ url: `/pages/product-detail/product-detail?id=${id}` });
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  box-sizing: border-box;
}
.search-row {
  margin-bottom: 20rpx;
}
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}
.card {
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid rgba(255, 209, 220, 0.2);
  padding: 16rpx;
  overflow: hidden;
}
.img {
  width: 100%;
  height: 260rpx;
  border-radius: 16rpx;
  background: #f5f5f5;
}
.t {
  font-size: 26rpx;
  font-weight: 700;
  color: #4a4a4a;
  margin-top: 12rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.sub {
  font-size: 22rpx;
  color: #888;
  margin-top: 6rpx;
}
.price {
  font-size: 28rpx;
  font-weight: 800;
  color: #ffb6c1;
  margin-top: 8rpx;
}
.tip {
  text-align: center;
  color: #999;
  padding: 40rpx;
}
</style>
