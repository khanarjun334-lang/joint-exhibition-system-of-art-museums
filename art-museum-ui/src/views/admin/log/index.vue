<template>
  <div class="log-manage">
    <el-card>
      <template #header><span>操作日志</span></template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="模块"><el-input v-model="queryParams.module" placeholder="请输入模块" clearable /></el-form-item>
        <el-form-item label="用户名"><el-input v-model="queryParams.username" placeholder="请输入用户名" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="module" label="模块" />
        <el-table-column prop="operation" label="操作" />
        <el-table-column prop="ip" label="IP" />
        <el-table-column prop="createTime" label="时间" width="180" />
      </el-table>
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, module: '', username: '' })

onMounted(() => loadData())

async function loadData() { loading.value = true; try { const res = await request.get('/logs', { params: queryParams }); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false } }
function resetQuery() { queryParams.module = ''; queryParams.username = ''; queryParams.pageNum = 1; loadData() }
</script>
