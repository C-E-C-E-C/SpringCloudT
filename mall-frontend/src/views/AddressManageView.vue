<template>
  <div class="page-address">
    <header class="top-nav">
      <div class="container nav-inner">
        <router-link class="logo" to="/">🍰 甜谧时分</router-link>
        <div class="right-links">
          <router-link to="/">首页</router-link>
          <router-link to="/checkout">🛒</router-link>
          <router-link to="/user-center">👤</router-link>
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
          <router-link to="/user-center">个人概览</router-link>
          <router-link to="/my-orders">我的订单</router-link>
          <router-link to="/coupon-center">优惠券包</router-link>
          <router-link to="/my-favorites">我的收藏</router-link>
          <router-link to="/address-manage" class="active">地址管理</router-link>
          <a href="#">客服中心</a>
          <a href="#">账号设置</a>
        </nav>
      </aside>

      <section class="main">
        <div class="card">
          <div class="title-row">
            <h2>收货地址</h2>
            <button class="btn primary" @click="showAddModal = true">
              <span>+ 新增地址</span>
            </button>
          </div>
          <p v-if="loading" class="hint">加载中…</p>
          <p v-else-if="loadError" class="load-err">{{ loadError }}</p>

          <div class="address-list" v-if="addresses.length > 0 && !loading">
            <div v-for="addr in addresses" :key="addr.id" class="address-card" :class="{ default: addr.isDefault }">
              <div class="addr-header">
                <span class="tag" v-if="addr.isDefault">默认地址</span>
                <span class="name">{{ addr.name }}</span>
                <span class="phone">{{ addr.phone }}</span>
              </div>
              <div class="addr-detail">
                <p>{{ addr.province }} {{ addr.city }} {{ addr.district }}</p>
                <p>{{ addr.detail }}</p>
              </div>
              <div class="addr-actions">
                <button v-if="!addr.isDefault" class="btn-text" @click="setDefault(addr.id)">设为默认</button>
                <button class="btn-text" @click="editAddress(addr)">编辑</button>
                <button class="btn-text danger" @click="deleteAddress(addr.id)">删除</button>
              </div>
            </div>
          </div>

          <div class="empty" v-else-if="!loading">
            <div class="empty-icon">📍</div>
            <p>还没有添加收货地址</p>
            <button class="btn primary" @click="showAddModal = true">添加新地址</button>
          </div>
        </div>
      </section>
    </main>

    <!-- 新增/编辑地址弹窗 -->
    <div class="modal" v-if="showAddModal" @click.self="showAddModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editingAddress ? '编辑地址' : '新增地址' }}</h3>
          <button class="close-btn" @click="showAddModal = false">✕</button>
        </div>
        <form class="modal-body" @submit.prevent="saveAddress">
          <label>
            <span>收货人姓名</span>
            <input v-model="form.name" placeholder="请输入收货人姓名" />
          </label>
          <label>
            <span>手机号码</span>
            <input v-model="form.phone" placeholder="请输入手机号码" />
          </label>
          <label>
            <span>所在地区</span>
            <div class="region-select">
              <select v-model="form.province" @change="onProvinceChange">
                <option value="">请选择省份</option>
                <option v-for="p in provinces" :key="p" :value="p">{{ p }}</option>
              </select>
              <select v-model="form.city" @change="onCityChange">
                <option value="">请选择城市</option>
                <option v-for="c in cities" :key="c" :value="c">{{ c }}</option>
              </select>
              <select v-model="form.district">
                <option value="">请选择区县</option>
                <option v-for="d in districts" :key="d" :value="d">{{ d }}</option>
              </select>
            </div>
          </label>
          <label>
            <span>详细地址</span>
            <textarea v-model="form.detail" placeholder="请输入详细地址，如街道、楼牌号等" rows="3"></textarea>
          </label>
          <label class="checkbox-label">
            <input type="checkbox" v-model="form.isDefault" />
            <span>设为默认地址</span>
          </label>
          <div class="modal-footer">
            <button type="button" class="btn" @click="showAddModal = false">取消</button>
            <button type="submit" class="btn primary">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue';
import { ElMessageBox } from 'element-plus';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '../stores/auth';
import { addressApi } from '../api';
import type { UserAddressApi } from '../api/types';
import { toastError, toastSuccess, toastWarning } from '../utils/feedback';

const auth = useAuthStore();
const { userId: authUserId } = storeToRefs(auth);
const showAddModal = ref(false);
const editingAddress = ref(false);
const loading = ref(false);
const loadError = ref<string | null>(null);

const form = reactive({
  id: null as number | null,
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
});

type UiAddr = {
  id: number;
  name: string;
  phone: string;
  province: string;
  city: string;
  district: string;
  detail: string;
  isDefault: boolean;
};

const addresses = ref<UiAddr[]>([]);

function mapToUi(a: UserAddressApi): UiAddr {
  return {
    id: a.id!,
    name: a.receiver,
    phone: a.phone,
    province: a.province || '',
    city: a.city || '',
    district: a.area || '',
    detail: a.detail,
    isDefault: a.isDefault === 1
  };
}

/** 从 `/api/user-address/page` 拉取并排序：默认地址在前。 */
async function loadAddresses() {
  if (auth.userId == null) {
    addresses.value = [];
    return;
  }
  loading.value = true;
  loadError.value = null;
  try {
    const p = await addressApi.page({ pageNum: 1, pageSize: 50, userId: auth.userId });
    let rows = p.records || [];
    rows = [...rows].sort((a, b) => (b.isDefault === 1 ? 1 : 0) - (a.isDefault === 1 ? 1 : 0));
    addresses.value = rows.map(mapToUi);
  } catch (e) {
    const msg = e instanceof Error ? e.message : '加载地址失败';
    loadError.value = msg;
    addresses.value = [];
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  void loadAddresses();
});

watch(
  () => authUserId.value,
  (uid) => {
    if (uid != null) {
      void loadAddresses();
    } else {
      addresses.value = [];
    }
  }
);

const provinces = ['上海市', '北京市', '广州市', '深圳市', '杭州市'];
const cities = ref<string[]>([]);
const districts = ref<string[]>([]);

const onProvinceChange = () => {
  form.city = '';
  form.district = '';
  cities.value = ['上海市'];
  districts.value = ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区', '浦东新区'];
};

const onCityChange = () => {
  form.district = '';
  districts.value = ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区', '浦东新区'];
};

const editAddress = (addr: any) => {
  editingAddress.value = true;
  form.id = addr.id;
  form.name = addr.name;
  form.phone = addr.phone;
  form.province = addr.province;
  form.city = addr.city;
  form.district = addr.district;
  form.detail = addr.detail;
  form.isDefault = addr.isDefault;
  showAddModal.value = true;
};

const setDefault = async (id: number) => {
  if (auth.userId == null) {
    return;
  }
  for (const a of addresses.value) {
    await addressApi.update({
      id: a.id,
      userId: auth.userId,
      receiver: a.name,
      phone: a.phone,
      province: a.province,
      city: a.city,
      area: a.district,
      detail: a.detail,
      isDefault: a.id === id ? 1 : 0
    });
  }
  addresses.value.forEach((a) => {
    a.isDefault = a.id === id;
  });
};

const deleteAddress = async (id: number) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除该地址吗？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    });
  } catch {
    return;
  }
  try {
    await addressApi.remove(id);
    addresses.value = addresses.value.filter((addr) => addr.id !== id);
    toastSuccess('地址已删除');
  } catch (e) {
    toastError((e as Error).message || '删除失败');
  }
};

const saveAddress = async () => {
  if (!form.name || !form.phone || !form.province || !form.city || !form.district || !form.detail) {
    toastWarning('请填写完整地址信息');
    return;
  }
  if (auth.userId == null) {
    toastWarning('请先登录');
    return;
  }
  const payload = {
    id: form.id || undefined,
    userId: auth.userId,
    receiver: form.name,
    phone: form.phone,
    province: form.province,
    city: form.city,
    area: form.district,
    detail: form.detail,
    isDefault: form.isDefault ? 1 : 0
  };
  try {
    if (editingAddress.value && form.id) {
      await addressApi.update(payload);
    } else {
      await addressApi.save({ ...payload, id: undefined });
    }
    await loadAddresses();
    toastSuccess(editingAddress.value ? '地址已更新' : '地址已保存');
    showAddModal.value = false;
    resetForm();
  } catch (e) {
    toastError((e as Error).message || '保存失败');
  }
};

const resetForm = () => {
  form.id = null;
  form.name = '';
  form.phone = '';
  form.province = '';
  form.city = '';
  form.district = '';
  form.detail = '';
  form.isDefault = false;
  editingAddress.value = false;
};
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
.menu {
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

.hint {
  margin: 0 0 8px 18px;
  color: #9e9e9e;
  font-size: 14px;
}

.load-err {
  margin: 0 0 8px 18px;
  color: #c62828;
  font-size: 14px;
}

.address-list {
  padding: 18px;
}

.address-card {
  border: 1px solid rgba(255, 209, 220, 0.2);
  border-radius: 20px;
  padding: 20px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.address-card.default {
  border-color: var(--pink-main);
  background: linear-gradient(135deg, rgba(255, 209, 220, 0.05), transparent);
}

.address-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 209, 220, 0.2);
}

.addr-header {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 12px;
}

.tag {
  padding: 4px 12px;
  border-radius: 999px;
  background: var(--pink-main);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
}

.name {
  font-weight: 600;
  font-size: 15px;
}

.phone {
  color: #999;
  font-size: 14px;
}

.addr-detail {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.addr-detail p {
  margin: 0 0 4px;
}

.addr-actions {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 209, 220, 0.15);
  display: flex;
  gap: 12px;
}

.btn-text {
  padding: 6px 16px;
  border: 0;
  background: transparent;
  color: #666;
  cursor: pointer;
  transition: color 0.3s ease;
}

.btn-text:hover {
  color: var(--pink-strong);
}

.btn-text.danger:hover {
  color: #ff6b6b;
}

.btn {
  padding: 8px 20px;
  border: 1px solid rgba(255, 209, 220, 0.4);
  border-radius: 999px;
  background: #fff;
  color: #666;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn:hover {
  border-color: var(--pink-main);
  color: var(--pink-main);
}

.btn.primary {
  background: var(--pink-main);
  color: #fff;
  border-color: var(--pink-main);
}

.btn.primary:hover {
  background: var(--pink-strong);
  border-color: var(--pink-strong);
  color: #fff;
}

.empty {
  padding: 80px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty p {
  color: #999;
  margin: 0 0 24px;
}

.empty .btn {
  display: inline-block;
}

.modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: grid;
  place-items: center;
  z-index: 100;
}

.modal-content {
  background: #fff;
  border-radius: 24px;
  width: min(600px, 90%);
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid rgba(255, 209, 220, 0.2);
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
}

.close-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 0;
  background: #f5f5f5;
  cursor: pointer;
  font-size: 18px;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #e5e5e5;
}

.modal-body {
  padding: 24px;
  display: grid;
  gap: 16px;
}

.modal-body label {
  display: grid;
  gap: 8px;
  color: #666;
  font-size: 14px;
}

.modal-body input,
.modal-body textarea,
.modal-body select {
  border: 1px solid rgba(255, 209, 220, 0.3);
  border-radius: 12px;
  padding: 12px;
  font-size: 14px;
  transition: border-color 0.3s ease;
}

.modal-body input:focus,
.modal-body textarea:focus,
.modal-body select:focus {
  outline: none;
  border-color: var(--pink-main);
}

.region-select {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.region-select select {
  width: 100%;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.checkbox-label input {
  width: 18px;
  height: 18px;
  accent-color: var(--pink-main);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}

@media (max-width: 1100px) {
  .body {
    grid-template-columns: 1fr;
  }

  .region-select {
    grid-template-columns: 1fr;
  }
}
</style>
