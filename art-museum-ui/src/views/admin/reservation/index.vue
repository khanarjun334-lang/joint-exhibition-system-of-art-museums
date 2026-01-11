<template>
  <div class="reservation-manage">
    <el-card>
      <template #header><span>预约管理</span></template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="已预约" :value="1" />
            <el-option label="已签到" :value="2" />
            <el-option label="已取消" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="reservationNo" label="预约编号" />
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="exhibitionName" label="展览" />
        <el-table-column prop="visitDate" label="参观日期" />
        <el-table-column prop="visitorName" label="参观人" />
        <el-table-column prop="visitorCount" label="人数" width="80" />
        <el-table-column prop="statusText" label="状态" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="success" @click="handleCheckin(row)" v-if="row.status === 1">核销</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReservationList, checkinReservation } from '@/api/reservation'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, status: null })

onMounted(() => loadData())

async function loadData() { loading.value = true; try { const res = await getReservationList(queryParams); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false } }
function resetQuery() { queryParams.status = null; queryParams.pageNum = 1; loadData() }
async function handleCheckin(row) { await ElMessageBox.confirm('确定核销该预约吗？', '提示', { type: 'warning' }); await checkinReservation(row.id); ElMessage.success('核销成功'); loadData() }
</script>
