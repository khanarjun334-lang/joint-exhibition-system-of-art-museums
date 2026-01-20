<template>
  <div class="reservation-manage">
    <el-card>
      <template #header><span>预约管理</span></template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="展览">
          <el-select 
            v-model="queryParams.exhibitionId" 
            placeholder="请选择展览" 
            clearable 
            filterable
            style="width: 200px"
          >
            <el-option 
              v-for="exhibition in exhibitions" 
              :key="exhibition.id" 
              :label="exhibition.title" 
              :value="exhibition.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="参观日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="已预约" :value="1" />
            <el-option label="已签到" :value="2" />
            <el-option label="已取消" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="reservationNo" label="预约编号" width="180" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="exhibitionName" label="展览名称" min-width="150" />
        <el-table-column prop="museumName" label="博物馆" width="120" />
        <el-table-column prop="visitDate" label="参观日期" width="110" />
        <el-table-column prop="visitTime" label="参观时段" width="120" />
        <el-table-column prop="visitorName" label="参观人" width="100" />
        <el-table-column prop="visitorPhone" label="联系电话" width="120" />
        <el-table-column prop="visitorCount" label="人数" width="70" />
        <el-table-column prop="statusText" label="状态" width="80" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleCancel(row)" v-if="row.status === 1">取消预约</el-button>
            <el-button link type="success" @click="handleCheckin(row)" v-if="row.status === 1">签到</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination 
        v-model:current-page="queryParams.pageNum" 
        v-model:page-size="queryParams.pageSize" 
        :total="total" 
        :page-sizes="[10, 20, 50]" 
        layout="total, sizes, prev, pager, next" 
        @size-change="loadData" 
        @current-change="loadData" 
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getReservationList, adminCancelReservation, adminCheckinReservation } from '@/api/reservation'
import { getExhibitionList } from '@/api/exhibition'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const exhibitions = ref([])
const dateRange = ref([])
const queryParams = reactive({ 
  pageNum: 1, 
  pageSize: 10, 
  status: null,
  exhibitionId: null,
  startDate: null,
  endDate: null
})

onMounted(() => {
  loadExhibitions()
  loadData()
})

async function loadExhibitions() {
  try {
    const res = await getExhibitionList({ pageNum: 1, pageSize: 1000 })
    exhibitions.value = res.data.records || []
  } catch (error) {
    console.error('Failed to load exhibitions:', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    // Handle date range
    const params = { ...queryParams }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    } else {
      delete params.startDate
      delete params.endDate
    }
    
    const res = await getReservationList(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error('Failed to load reservations:', error)
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.status = null
  queryParams.exhibitionId = null
  queryParams.pageNum = 1
  dateRange.value = []
  loadData()
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' })
    await adminCancelReservation(row.id)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
      console.error('Failed to cancel:', error)
    }
  }
}

async function handleCheckin(row) {
  try {
    await ElMessageBox.confirm('确定签到该预约吗？', '提示', { type: 'warning' })
    await adminCheckinReservation(row.id)
    ElMessage.success('签到成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('签到失败')
      console.error('Failed to checkin:', error)
    }
  }
}
</script>
