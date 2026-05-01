<template>
  <el-card>
    <template #header>
      <div class="toolbar">
        <strong>商品管理</strong>
        <el-button type="primary" @click="fetchProducts">刷新</el-button>
      </div>
    </template>
    <el-table :data="list" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="商品名" width="200" />
      <el-table-column prop="categoryId" label="分类" width="120" />
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="price" label="价格" width="120" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleEdit(row.id)">编辑</el-button>
          <el-button text type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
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

const list = ref<any[]>([]);
const loading = ref(false);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

const fetchProducts = async () => {
  loading.value = true;
  try {
    const params = new URLSearchParams({
      pageNum: String(currentPage.value),
      pageSize: String(pageSize.value)
    });
    const response = await fetch(`/api/product/page?${params}`, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('adminToken')
      }
    });

    const data = await response.json();
    if (data.code === 200) {
      list.value = data.data.records;
      total.value = data.data.total;
    } else {
      ElMessage.error(data.message || '获取商品列表失败');
    }
  } catch (error) {
    ElMessage.error('获取商品列表失败');
  } finally {
    loading.value = false;
  }
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchProducts();
};

const handleEdit = (id: number) => {
  console.log('编辑商品', id);
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    const response = await fetch(`/api/product/${id}`, {
      method: 'DELETE',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('adminToken')
      }
    });

    const data = await response.json();
    if (data.code === 200) {
      ElMessage.success('删除成功');
      fetchProducts();
    } else {
      ElMessage.error(data.message || '删除失败');
    }
  } catch (error) {
    ElMessage.error('删除失败');
  }
};

onMounted(() => {
  fetchProducts();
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
