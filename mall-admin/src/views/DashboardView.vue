<template>
  <section class="cards">
    <el-card class="stat"><p>今日销售额</p><h2>￥86,420</h2></el-card>
    <el-card class="stat"><p>待发货订单</p><h2>132</h2></el-card>
    <el-card class="stat"><p>新增用户</p><h2>248</h2></el-card>
    <el-card class="stat"><p>售后工单</p><h2>17</h2></el-card>
  </section>

  <el-card class="chart-card">
    <div ref="chartRef" class="chart"></div>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import * as echarts from 'echarts';

const chartRef = ref<HTMLDivElement>();

onMounted(() => {
  if (!chartRef.value) return;
  const chart = echarts.init(chartRef.value);
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value' },
    series: [
      {
        data: [12, 20, 18, 25, 32, 40, 36],
        type: 'line',
        smooth: true,
        areaStyle: {},
        lineStyle: { color: '#22c55e' }
      }
    ]
  });
});
</script>
