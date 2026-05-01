<template>
  <div class="admin-shell" v-if="$route.path !== '/login'">
    <aside class="sider">
      <h1>🍰 甜蜜商城</h1>
      <p class="brand-sub">Sweet Moments Admin</p>
      <router-link to="/">仪表盘</router-link>
      <router-link
        v-for="module in moduleConfigs"
        :key="module.key"
        :to="`/modules/${module.key}`"
      >
        {{ module.name }}
      </router-link>
      <el-button class="logout" @click="logout">退出</el-button>
    </aside>
    <div class="content">
      <header class="header">
        <div>
          <strong>甜蜜商城管理后台</strong>
          <p>欢迎回来，{{ admin.name }}</p>
        </div>
      </header>
      <main>
        <router-view />
      </main>
    </div>
  </div>
  <router-view v-else />
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAdminStore } from './stores/admin';
import { moduleConfigs } from './config/modules';

const admin = useAdminStore();
const router = useRouter();

const logout = () => {
  admin.logout();
  router.push('/login');
};
</script>
