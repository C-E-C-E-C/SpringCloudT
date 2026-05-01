<template>
  <div class="login-page">
    <el-card class="login-panel">
      <h2>管理后台登录</h2>
      <el-form :model="form" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="admin" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="123456" />
        </el-form-item>
      </el-form>
      <el-button class="w100" type="primary" @click="submit">登录后台</el-button>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAdminStore } from '../stores/admin';
import { adminApi } from '../api';

const router = useRouter();
const admin = useAdminStore();

const form = reactive({
  username: 'admin',
  password: '123456'
});

const submit = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号密码');
    return;
  }
  try {
    const res = await adminApi.login({
      username: form.username,
      password: form.password
    });
    const loginData = res.data || {};
    admin.login({
      name: loginData.nickname || loginData.username || form.username,
      token: loginData.token || ''
    });
    ElMessage.success('欢迎回来');
    router.push('/');
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : '登录失败';
    ElMessage.error(message);
  }
};
</script>
