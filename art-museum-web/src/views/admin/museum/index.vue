<template>
  <div class="museum-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>美术馆管理</span>
          <el-button type="primary" @click="handleAdd">新增美术馆</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="名称">
          <el-input v-model="queryParams.name" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="openTime" label="开放时间" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '开放' : '关闭' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleHalls(row)">展厅</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="封面图片">
          <div class="image-upload-wrapper">
            <el-input v-model="form.coverImage" placeholder="图片URL" style="flex:1" />
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="(res) => form.coverImage = res.data"
              accept="image/*">
              <el-button type="primary">上传图片</el-button>
            </el-upload>
          </div>
          <img v-if="form.coverImage" :src="form.coverImage" style="width:100%;max-height:200px;object-fit:cover;margin-top:8px;border-radius:4px" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTime">
          <el-input v-model="form.openTime" placeholder="如: 9:00-17:00（简要描述）" />
        </el-form-item>
        <el-form-item label="工作日时间">
          <el-input v-model="form.weekdayOpenTime" placeholder="如: 09:00-17:00" />
        </el-form-item>
        <el-form-item label="周末时间">
          <el-input v-model="form.weekendOpenTime" placeholder="如: 09:00-18:00" />
        </el-form-item>
        <el-form-item label="休息日">
          <el-input v-model="form.closedDays" placeholder="如: 周一" />
        </el-form-item>
        <el-form-item label="交通指南">
          <el-input v-model="form.transportation" type="textarea" :rows="4" placeholder="地铁、公交等交通信息" />
        </el-form-item>
        <el-form-item label="停车信息">
          <el-input v-model="form.parkingInfo" type="textarea" :rows="2" placeholder="停车场位置、收费等信息" />
        </el-form-item>
        <el-form-item label="设施服务">
          <el-input v-model="form.facilities" type="textarea" :rows="3" placeholder="如: 停车场,咖啡厅,母婴室（逗号分隔）" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">开放</el-radio>
            <el-radio :label="0">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 展厅管理对话框 -->
    <el-dialog v-model="hallDialogVisible" :title="'展厅管理 - ' + currentMuseum.name" width="800px">
      <div class="hall-header">
        <el-button type="primary" size="small" @click="handleAddHall">新增展厅</el-button>
      </div>
      <el-table :data="hallList" v-loading="hallLoading">
        <el-table-column prop="name" label="展厅名称" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="area" label="面积(㎡)" width="100" />
        <el-table-column prop="capacity" label="容量(人)" width="100" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEditHall(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDeleteHall(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    
    <!-- 展厅表单对话框 -->
    <el-dialog v-model="hallFormVisible" :title="hallFormTitle" width="500px">
      <el-form ref="hallFormRef" :model="hallForm" :rules="hallRules" label-width="100px">
        <el-form-item label="展厅名称" prop="name">
          <el-input v-model="hallForm.name" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input v-model="hallForm.floor" placeholder="如: 1F, B1" />
        </el-form-item>
        <el-form-item label="面积(㎡)" prop="area">
          <el-input-number v-model="hallForm.area" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="容量(人)" prop="capacity">
          <el-input-number v-model="hallForm.capacity" :min="0" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="hallForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="hallForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hallFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleHallSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getMuseumList, createMuseum, updateMuseum, deleteMuseum, getMuseumHalls, createMuseumHall, updateMuseumHall, deleteMuseumHall } from '@/api/museum'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '' })
const form = reactive({ 
  id: null, 
  name: '', 
  description: '', 
  coverImage: '', 
  address: '', 
  phone: '', 
  openTime: '', 
  weekdayOpenTime: '',
  weekendOpenTime: '',
  closedDays: '',
  transportation: '',
  parkingInfo: '',
  facilities: '',
  status: 1 
})
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

// 展厅管理
const hallDialogVisible = ref(false)
const hallFormVisible = ref(false)
const hallFormTitle = ref('')
const hallLoading = ref(false)
const hallList = ref([])
const currentMuseum = ref({})
const hallFormRef = ref()
const hallForm = reactive({ id: null, name: '', floor: '', area: 0, capacity: 0, description: '', status: 1 })
const hallRules = { name: [{ required: true, message: '请输入展厅名称', trigger: 'blur' }] }

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getMuseumList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.name = ''
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增美术馆'
  Object.assign(form, { 
    id: null, 
    name: '', 
    description: '', 
    coverImage: '', 
    address: '', 
    phone: '', 
    openTime: '', 
    weekdayOpenTime: '',
    weekendOpenTime: '',
    closedDays: '',
    transportation: '',
    parkingInfo: '',
    facilities: '',
    status: 1 
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑美术馆'
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await updateMuseum(form.id, form)
    ElMessage.success('更新成功')
  } else {
    await createMuseum(form)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该美术馆吗？', '提示', { type: 'warning' })
  await deleteMuseum(row.id)
  ElMessage.success('删除成功')
  loadData()
}

// 展厅管理方法
async function handleHalls(row) {
  currentMuseum.value = row
  hallDialogVisible.value = true
  await loadHalls()
}

async function loadHalls() {
  hallLoading.value = true
  try {
    const res = await getMuseumHalls(currentMuseum.value.id)
    hallList.value = res.data || []
  } finally {
    hallLoading.value = false
  }
}

function handleAddHall() {
  hallFormTitle.value = '新增展厅'
  Object.assign(hallForm, { id: null, name: '', floor: '', area: 0, capacity: 0, description: '', status: 1 })
  hallFormVisible.value = true
}

function handleEditHall(row) {
  hallFormTitle.value = '编辑展厅'
  Object.assign(hallForm, row)
  hallFormVisible.value = true
}

async function handleHallSubmit() {
  await hallFormRef.value.validate()
  if (hallForm.id) {
    await updateMuseumHall(hallForm.id, hallForm)
    ElMessage.success('更新成功')
  } else {
    await createMuseumHall(currentMuseum.value.id, hallForm)
    ElMessage.success('创建成功')
  }
  hallFormVisible.value = false
  loadHalls()
}

async function handleDeleteHall(row) {
  await ElMessageBox.confirm('确定删除该展厅吗？', '提示', { type: 'warning' })
  await deleteMuseumHall(row.id)
  ElMessage.success('删除成功')
  loadHalls()
}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.hall-header { margin-bottom: 16px; }
.image-upload-wrapper { display: flex; gap: 8px; width: 100%; }
</style>
