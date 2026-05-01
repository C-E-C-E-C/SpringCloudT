<template>
  <el-card>
    <template #header>
      <div class="toolbar">
        <strong>订单管理</strong>
        <el-button type="primary" @click="fetchOrders">刷新</el-button>
      </div>
    </template>
    <el-table :data="orders" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="username" label="用户" width="120" />
      <el-table-column prop="totalPrice" label="金额" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ statusMap[row.status] }}</el-tag>
          <el-button text type="success" size="small" @click="handleShip(row.orderNo)" v-if="row.status === 2">发货</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleViewDetail(row.orderNo)">详情</el-button>
          <el-button text type="success" size="small" @click="handleShip(row.orderNo)" v-if="row.status === 1">发货</el-button>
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

const orders = ref<any[]>([]);
const loading = ref(false);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

const statusMap: Record<number, string> = {
  0: '待支付',
  1: '待制作',
  2: '配送中',
  3: '待评价',
  4: '已完成'
};

const getStatusType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: 'info',
    4: 'success'
  };
  return typeMap[status] || 'info';
};

const fetchOrders = async () => {
  loading.value = true;
  try {
    const params = new URLSearchParams({
      pageNum: String(currentPage.value),
      pageSize: String(pageSize.value)
    });
    const response = await fetch(`/api/order/page?${params}`, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('adminToken')
      }
    });

    const data = await response.json();
    if (data.code === 200) {
      orders.value = data.data.records;
      total.value = data.data.total;
    } else {
      ElMessage.error(data.message || '获取订单列表失败');
    }
  } catch (error) {
    ElMessage.error('获取订单列表失败');
  } finally {
    loading.value = false;
  }
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchOrders();
};

const handleViewDetail = (orderNo: string) => {
  console.log('查看订单详情', orderNo);
};

const handleShip = (orderNo: string) => {
  console.log('发货', orderNo);
};



onMounted(() => {
  fetchOrders();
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
