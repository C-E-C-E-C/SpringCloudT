<template>
  <el-card>
    <template #header>
      <div class="toolbar">
        <strong>用户管理</strong>
        <el-button type="primary" @click="fetchUsers">刷新</el-button>
      </div>
    </template>
    <el-table :data="users" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="180" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="role" label="角色" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleView(row.id)">查看</el-button>
          <el-button text type="warning" size="small" @click="handleFreeze(row.id, row.status)" v-if="row.status === 1">禁用</el-button>
          <el-button text type="success" size="small" @click="handleFreeze(row.id, row.status)" v-else>启用</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';

const users = ref<any[]>([]);
const loading = ref(false);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

const fetchUsers = async () => {
  loading.value = true;
  try {
    const params = new URLSearchParams({
      pageNum: String(currentPage.value),
      pageSize: String(pageSize.value)
    });
    const response = await fetch(`/api/user-info/page?${params}`, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('adminToken')
      }
    });

    const data = await response.json();
    if (data.code === 200) {
      users.value = data.data.records;
      total.value = data.data.total;
    } else {
      ElMessage.error(data.message || '获取用户列表失败');
    }
  } catch (error) {
    ElMessage.error('获取用户列表失败');
  } finally {
    loading.value = false;
  }
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchUsers();
};

const handleView = (id: number) => {
  console.log('查看用户详情', id);
};

const handleFreeze = async (id: number, status: number) => {
  try {
    await ElMessageBox.confirm('确定要' + (status === 1 ? '禁用' : '启用') + '该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    const response = await fetch(`/api/user-info/${id}`, {
      method: 'PUT',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('adminToken'),
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ status: status === 1 ? 0 : 1 })
    });

    const data = await response.json();
    if (data.code === 200) {
      ElMessage.success('操作成功');
      fetchUsers();
    } else {
      ElMessage.error(data.message || '操作失败');
    }
  } catch (error) {
    ElMessage.error('操作失败');
  }
};

onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
