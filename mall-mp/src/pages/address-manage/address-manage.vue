<template>
  <view class="page">
    <view v-if="!auth.isLoggedIn" class="card hint-card">
      <text class="h2">地址管理</text>
      <text class="p">请先登录后管理收货地址</text>
      <up-button type="primary" shape="circle" text="去登录" @click="goLogin" />
    </view>

    <view v-else>
      <view class="title-row card">
        <text class="h2">收货地址</text>
        <up-button type="primary" shape="circle" size="small" plain text="+ 新增" @click="openAdd" />
      </view>

      <view v-if="loading && list.length === 0" class="card">
        <text class="p">加载中…</text>
      </view>
      <view v-else-if="loadError" class="card">
        <text class="err">{{ loadError }}</text>
        <up-button type="primary" shape="circle" plain text="重试" @click="loadList" />
      </view>
      <view v-else-if="list.length === 0" class="card">
        <up-empty mode="data" text="还没有收货地址" />
        <up-button type="primary" shape="circle" text="添加地址" class="mt" @click="openAdd" />
      </view>
      <view v-else class="addr-list">
        <view v-for="a in list" :key="a.id" class="card addr-card">
          <view class="addr-head">
            <text v-if="a.isDefault" class="tag">默认</text>
            <text class="name">{{ a.receiver }}</text>
            <text class="phone">{{ a.phone }}</text>
          </view>
          <text class="addr-line">{{ a.province }} {{ a.city }} {{ a.area }}</text>
          <text class="addr-line detail">{{ a.detail }}</text>
          <view class="actions">
            <text v-if="!a.isDefault" class="link" @click="setDefault(a.id!)">设为默认</text>
            <text class="link" @click="goCheckoutWith(a.id!)">去结算</text>
            <text class="link" @click="openEdit(a)">编辑</text>
            <text class="link danger" @click="onDelete(a.id!)">删除</text>
          </view>
        </view>
      </view>
    </view>

    <view v-if="showForm" class="mask" @click.self="closeForm">
      <view class="sheet" @click.stop>
        <view class="popup-title">{{ editing ? "编辑地址" : "新增地址" }}</view>
        <scroll-view scroll-y class="popup-scroll">
          <up-form label-position="top" label-width="auto">
            <up-form-item label="收货人">
              <up-input v-model="form.receiver" border="surround" placeholder="姓名" />
            </up-form-item>
            <up-form-item label="手机号">
              <up-input v-model="form.phone" border="surround" type="number" placeholder="手机号" />
            </up-form-item>
            <up-form-item label="省">
              <up-input v-model="form.province" border="surround" placeholder="省" />
            </up-form-item>
            <up-form-item label="市">
              <up-input v-model="form.city" border="surround" placeholder="市" />
            </up-form-item>
            <up-form-item label="区/县">
              <up-input v-model="form.area" border="surround" placeholder="区/县" />
            </up-form-item>
            <up-form-item label="详细地址">
              <up-input v-model="form.detail" border="surround" placeholder="街道、门牌号等" />
            </up-form-item>
            <up-form-item label="默认地址">
              <switch :checked="form.isDefault === 1" @change="onDefaultSwitch" color="#ffb6c1" />
            </up-form-item>
          </up-form>
        </scroll-view>
        <view class="popup-btns">
          <up-button shape="circle" plain text="取消" @click="closeForm" />
          <up-button type="primary" shape="circle" text="保存" :loading="saving" @click="save" />
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { onPullDownRefresh, onShow } from "@dcloudio/uni-app";
import { addressService } from "@/services/address.service";
import type { UserAddressApi } from "@/types";
import { useAuthStore } from "@/store/auth";
import { useCartStore } from "@/store/cart";

const auth = useAuthStore();
const cart = useCartStore();
const loading = ref(false);
const loadError = ref("");
const list = ref<UserAddressApi[]>([]);
const showForm = ref(false);
const editing = ref(false);
const saving = ref(false);

const form = reactive({
  id: undefined as number | undefined,
  receiver: "",
  phone: "",
  province: "",
  city: "",
  area: "",
  detail: "",
  isDefault: 0 as number,
});

function goLogin() {
  uni.navigateTo({
    url: `/pages/login/login?redirect=${encodeURIComponent("/pages/address-manage/address-manage")}`,
  });
}

function goCheckoutWith(addressId: number) {
  if (cart.isEmpty) {
    uni.showToast({ title: "请先在购物车添加商品", icon: "none" });
    return;
  }
  uni.navigateTo({
    url: `/pages/checkout/checkout?addressId=${addressId}`,
  });
}

function resetForm() {
  form.id = undefined;
  form.receiver = "";
  form.phone = "";
  form.province = "";
  form.city = "";
  form.area = "";
  form.detail = "";
  form.isDefault = 0;
  editing.value = false;
}

function closeForm() {
  showForm.value = false;
  resetForm();
}

function openAdd() {
  resetForm();
  editing.value = false;
  showForm.value = true;
}

function openEdit(a: UserAddressApi) {
  editing.value = true;
  form.id = a.id;
  form.receiver = a.receiver;
  form.phone = a.phone;
  form.province = a.province || "";
  form.city = a.city || "";
  form.area = a.area || "";
  form.detail = a.detail;
  form.isDefault = a.isDefault === 1 ? 1 : 0;
  showForm.value = true;
}

function onDefaultSwitch(e: Event) {
  const ce = e as unknown as CustomEvent<{ value?: boolean }>;
  form.isDefault = ce.detail?.value ? 1 : 0;
}

async function loadList() {
  if (auth.userId == null) {
    list.value = [];
    return;
  }
  loading.value = true;
  loadError.value = "";
  try {
    const p = await addressService.page({ pageNum: 1, pageSize: 50, userId: auth.userId });
    let rows = p.records || [];
    rows = [...rows].sort((a, b) => (b.isDefault === 1 ? 1 : 0) - (a.isDefault === 1 ? 1 : 0));
    list.value = rows;
  } catch (e) {
    loadError.value = e instanceof Error ? e.message : "加载失败";
    list.value = [];
  } finally {
    loading.value = false;
    uni.stopPullDownRefresh();
  }
}

async function setDefault(id: number) {
  const uid = auth.userId;
  if (uid == null) return;
  try {
    for (const a of list.value) {
      await addressService.update({
        id: a.id,
        userId: uid,
        receiver: a.receiver,
        phone: a.phone,
        province: a.province,
        city: a.city,
        area: a.area,
        detail: a.detail,
        isDefault: a.id === id ? 1 : 0,
      });
    }
    uni.showToast({ title: "已设为默认", icon: "success" });
    await loadList();
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "操作失败", icon: "none" });
  }
}

function onDelete(id: number) {
  uni.showModal({
    title: "提示",
    content: "删除后不可恢复，确定删除该地址吗？",
    confirmText: "删除",
    confirmColor: "#e54d42",
    success: async (res) => {
      if (!res.confirm) return;
      try {
        await addressService.remove(id);
        list.value = list.value.filter((x) => x.id !== id);
        uni.showToast({ title: "已删除", icon: "success" });
      } catch (e) {
        uni.showToast({ title: e instanceof Error ? e.message : "删除失败", icon: "none" });
      }
    },
  });
}

async function save() {
  const uid = auth.userId;
  if (uid == null) {
    uni.showToast({ title: "请先登录", icon: "none" });
    return;
  }
  if (!form.receiver.trim() || !form.phone.trim() || !form.detail.trim()) {
    uni.showToast({ title: "请填写收货人、手机号和详细地址", icon: "none" });
    return;
  }
  if (!form.province.trim() || !form.city.trim() || !form.area.trim()) {
    uni.showToast({ title: "请填写省、市、区/县", icon: "none" });
    return;
  }
  const payload: UserAddressApi = {
    id: form.id,
    userId: uid,
    receiver: form.receiver.trim(),
    phone: form.phone.trim(),
    province: form.province.trim(),
    city: form.city.trim(),
    area: form.area.trim(),
    detail: form.detail.trim(),
    isDefault: form.isDefault,
  };
  saving.value = true;
  try {
    if (editing.value && form.id) {
      await addressService.update(payload);
    } else {
      await addressService.save({ ...payload, id: undefined });
    }
    uni.showToast({ title: editing.value ? "已更新" : "已保存", icon: "success" });
    closeForm();
    await loadList();
  } catch (e) {
    uni.showToast({ title: e instanceof Error ? e.message : "保存失败", icon: "none" });
  } finally {
    saving.value = false;
  }
}

onShow(() => {
  void loadList();
});

onPullDownRefresh(() => {
  void loadList();
});
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #fffef8;
  padding: 24rpx;
  box-sizing: border-box;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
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
  font-size: 26rpx;
  color: #666;
}
.hint-card .p {
  display: block;
  margin: 16rpx 0 32rpx;
}
.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}
.title-row .h2 {
  margin: 0;
}
.addr-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}
.addr-card {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}
.addr-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
}
.tag {
  font-size: 20rpx;
  color: #fff;
  background: #ffb6c1;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
}
.name {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
}
.phone {
  font-size: 26rpx;
  color: #666;
}
.addr-line {
  font-size: 26rpx;
  color: #555;
  line-height: 1.4;
}
.addr-line.detail {
  color: #888;
}
.actions {
  display: flex;
  gap: 32rpx;
  margin-top: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid rgba(255, 209, 220, 0.25);
}
.link {
  font-size: 26rpx;
  color: #ffb6c1;
}
.link.danger {
  color: #e54d42;
}
.err {
  font-size: 26rpx;
  color: #e54d42;
  display: block;
  margin-bottom: 24rpx;
}
.mt {
  margin-top: 32rpx;
}
.mask {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}
.sheet {
  width: 100%;
  max-height: 85vh;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  padding: 32rpx;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}
.popup-title {
  font-size: 32rpx;
  font-weight: 800;
  color: #ffb6c1;
  margin-bottom: 24rpx;
  text-align: center;
}
.popup-scroll {
  max-height: 55vh;
  flex: 1;
}
.popup-btns {
  display: flex;
  gap: 24rpx;
  margin-top: 24rpx;
}
.popup-btns :deep(.u-button) {
  flex: 1;
}
</style>
