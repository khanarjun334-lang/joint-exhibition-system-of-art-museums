<template>
  <div class="exhibition-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>展览管理</span>
          <el-button type="primary" @click="handleAdd">新增展览</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <!-- 超级管理员才显示美术馆筛选 -->
        <el-form-item v-if="userStore.isSuperAdmin" label="美术馆">
          <el-select v-model="queryParams.museumId" placeholder="全部" clearable style="width: 200px">
            <el-option
              v-for="museum in museums"
              :key="museum.id"
              :label="museum.name"
              :value="museum.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="queryParams.name" placeholder="请输入名称" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <!-- 超级管理员才显示美术馆列 -->
        <el-table-column v-if="userStore.isSuperAdmin" prop="museumName" label="美术馆" />
        <el-table-column prop="startDate" label="开始日期" />
        <el-table-column prop="endDate" label="结束日期" />
        <el-table-column prop="statusText" label="状态" />
        <el-table-column label="操作" width="340">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="info" @click="handleManageArtworks(row)">艺术品</el-button>
            <el-button link type="warning" @click="handleSubmitAudit(row)" v-if="row.status === 0 || row.status === 5">提交审核</el-button>
            <el-button link type="success" @click="handleAudit(row, true)" v-if="row.status === 1">通过</el-button>
            <el-button link type="danger" @click="handleAudit(row, false)" v-if="row.status === 1">拒绝</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <!-- 基本信息对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        
        <!-- 超级管理员才显示美术馆选择器 -->
        <el-form-item v-if="userStore.isSuperAdmin" label="美术馆" prop="museumId">
          <el-select v-model="form.museumId" placeholder="请选择美术馆" style="width:100%">
            <el-option v-for="m in museums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        
        <!-- 美术馆管理员/员工：显示当前美术馆（只读） -->
        <el-form-item v-else label="所属美术馆">
          <el-input :value="userStore.userInfo?.museumName || '当前美术馆'" disabled />
        </el-form-item>
        
        <el-form-item label="封面图片" prop="coverImage">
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
        <el-form-item label="日期范围">
          <el-date-picker v-model="form.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" style="width: 45%" />
          <span style="margin: 0 5px">-</span>
          <el-date-picker v-model="form.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 45%" />
        </el-form-item>
        <el-form-item label="每日限额"><el-input-number v-model="form.dailyLimit" :min="1" /></el-form-item>
        <el-form-item label="票价"><el-input-number v-model="form.ticketPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="每日开放时间">
          <el-time-picker 
            v-model="form.dailyOpenTime" 
            is-range 
            range-separator="-"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="休息日"><el-input v-model="form.closedDays" placeholder="例如: 周一" /></el-form-item>
        <el-form-item label="策展人"><el-input v-model="form.curator" /></el-form-item>
        <el-form-item label="策展人寄语"><el-input v-model="form.curatorNote" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="参观须知"><el-input v-model="form.visitNotice" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="展览主题"><el-input v-model="form.theme" /></el-form-item>
        <el-form-item label="展览亮点"><el-input v-model="form.highlights" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>

    <!-- 艺术品管理对话框 -->
    <el-dialog v-model="artworkDialogVisible" title="展览艺术品管理" width="800px">
      <div class="artwork-manage-header">
        <span>当前展览：{{ currentExhibition?.name }}</span>
        <el-button type="primary" size="small" @click="showAddArtwork = true">添加艺术品</el-button>
      </div>
      <el-table :data="exhibitionArtworks" v-loading="artworkLoading" max-height="400">
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image :src="row.coverImage" style="width: 50px; height: 50px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleRemoveArtwork(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 添加艺术品 -->
      <div v-if="showAddArtwork" class="add-artwork-section">
        <el-divider>添加艺术品</el-divider>
        <el-select v-model="selectedArtworkId" placeholder="选择艺术品" filterable style="width: 300px">
          <el-option v-for="a in availableArtworks" :key="a.id" :label="`${a.name} - ${a.author}`" :value="a.id" />
        </el-select>
        <el-button type="primary" @click="handleAddArtwork" :disabled="!selectedArtworkId" style="margin-left: 10px">确认添加</el-button>
        <el-button @click="showAddArtwork = false">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getExhibitionList, createExhibition, updateExhibition, deleteExhibition, publishExhibition, getExhibitionArtworks, addArtworkToExhibition, removeArtworkFromExhibition, submitExhibitionForAudit, auditExhibition } from '@/api/exhibition'
import { getAllMuseums } from '@/api/museum'
import { getArtworkList } from '@/api/artwork'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const museums = ref([])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const artworkDialogVisible = ref(false)
const artworkLoading = ref(false)
const currentExhibition = ref(null)
const exhibitionArtworks = ref([])
const allArtworks = ref([])
const showAddArtwork = ref(false)
const selectedArtworkId = ref(null)

const availableArtworks = computed(() => {
  const existingIds = exhibitionArtworks.value.map(a => a.id)
  return allArtworks.value.filter(a => !existingIds.includes(a.id))
})

const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', museumId: null })
const form = reactive({ 
  id: null, 
  name: '', 
  museumId: null, 
  coverImage: '',
  description: '', 
  startDate: '', 
  endDate: '', 
  dailyLimit: 100, 
  ticketPrice: 0, 
  dailyOpenTime: '', 
  closedDays: '', 
  curator: '', 
  curatorNote: '', 
  visitNotice: '', 
  theme: '', 
  highlights: '' 
})
const rules = { 
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }], 
  museumId: [{ required: true, message: '请选择美术馆', trigger: 'change' }],
  coverImage: [{ required: true, message: '请上传封面图片', trigger: 'blur' }]
}

onMounted(async () => {
  loadData()
  const [museumRes, artworkRes] = await Promise.all([getAllMuseums(), getArtworkList({ pageNum: 1, pageSize: 1000 })])
  museums.value = museumRes.data
  allArtworks.value = artworkRes.data.records || []
})

async function loadData() { loading.value = true; try { const res = await getExhibitionList(queryParams); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false } }
function resetQuery() { 
  queryParams.name = ''
  queryParams.museumId = null
  queryParams.pageNum = 1
  loadData() 
}
function handleAdd() { 
  dialogTitle.value = '新增展览'; 
  Object.assign(form, { 
    id: null, 
    name: '', 
    museumId: userStore.isSuperAdmin ? null : userStore.userInfo?.museumId, 
    coverImage: '',
    description: '', 
    startDate: '', 
    endDate: '', 
    dailyLimit: 100, 
    ticketPrice: 0, 
    dailyOpenTime: '', 
    closedDays: '', 
    curator: '', 
    curatorNote: '', 
    visitNotice: '', 
    theme: '', 
    highlights: '' 
  }); 
  dialogVisible.value = true 
}
function handleEdit(row) { 
  dialogTitle.value = '编辑展览'
  Object.assign(form, row)
  
  // 处理时间范围格式转换：将 "HH:mm-HH:mm" 转换为数组 [startTime, endTime]
  if (typeof form.dailyOpenTime === 'string' && form.dailyOpenTime.includes('-')) {
    const times = form.dailyOpenTime.split('-')
    if (times.length === 2) {
      form.dailyOpenTime = times
    }
  }
  
  dialogVisible.value = true 
}

async function handleManageArtworks(row) {
  currentExhibition.value = row
  showAddArtwork.value = false
  selectedArtworkId.value = null
  artworkDialogVisible.value = true
  await loadExhibitionArtworks()
}

async function loadExhibitionArtworks() {
  artworkLoading.value = true
  try {
    const res = await getExhibitionArtworks(currentExhibition.value.id)
    exhibitionArtworks.value = res.data || []
  } finally { artworkLoading.value = false }
}

async function handleAddArtwork() {
  await addArtworkToExhibition(currentExhibition.value.id, selectedArtworkId.value)
  ElMessage.success('添加成功')
  selectedArtworkId.value = null
  await loadExhibitionArtworks()
}

async function handleRemoveArtwork(row) {
  await ElMessageBox.confirm('确定从展览中移除该艺术品吗？', '提示', { type: 'warning' })
  await removeArtworkFromExhibition(currentExhibition.value.id, row.id)
  ElMessage.success('移除成功')
  await loadExhibitionArtworks()
}

async function handleSubmit() { 
  await formRef.value.validate()
  
  // 处理时间范围格式转换
  const submitData = { ...form }
  if (Array.isArray(form.dailyOpenTime) && form.dailyOpenTime.length === 2) {
    // el-time-picker 返回数组 [startTime, endTime]，需要转换为 "HH:mm-HH:mm" 格式
    submitData.dailyOpenTime = `${form.dailyOpenTime[0]}-${form.dailyOpenTime[1]}`
  }
  
  if (form.id) { 
    await updateExhibition(form.id, submitData)
    ElMessage.success('更新成功') 
  } else { 
    await createExhibition(submitData)
    ElMessage.success('创建成功') 
  }
  
  dialogVisible.value = false
  loadData() 
}
async function handleDelete(row) { await ElMessageBox.confirm('确定删除该展览吗？', '提示', { type: 'warning' }); await deleteExhibition(row.id); ElMessage.success('删除成功'); loadData() }
async function handlePublish(row) { await ElMessageBox.confirm('确定发布该展览吗？', '提示', { type: 'warning' }); await publishExhibition(row.id); ElMessage.success('发布成功'); loadData() }

async function handleSubmitAudit(row) { 
  await ElMessageBox.confirm('确定提交该展览进行审核吗？', '提示', { type: 'warning' })
  await submitExhibitionForAudit(row.id)
  ElMessage.success('提交审核成功')
  loadData() 
}

async function handleAudit(row, approved) {
  if (approved) {
    await ElMessageBox.confirm('确定审核通过该展览吗？', '提示', { type: 'warning' })
    await auditExhibition(row.id, true, '')
    ElMessage.success('审核通过')
  } else {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '审核拒绝', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '拒绝原因不能为空'
    })
    await auditExhibition(row.id, false, value)
    ElMessage.success('已拒绝')
  }
  loadData()
}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.artwork-manage-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.add-artwork-section { margin-top: 16px; padding: 16px; background: #f5f7fa; border-radius: 8px; }
.image-upload-wrapper { display: flex; gap: 8px; width: 100%; }
</style>
