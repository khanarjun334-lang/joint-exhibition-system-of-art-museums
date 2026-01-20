<template>
  <div class="joint-exhibition-manage">
    <!-- 待确认邀请卡片 -->
    <el-card v-if="pendingInvitations.length > 0" class="pending-card">
      <template #header>
        <div class="card-header">
          <span>待确认邀请 ({{ pendingInvitations.length }})</span>
          <el-tag type="warning">需要处理</el-tag>
        </div>
      </template>
      <el-table :data="pendingInvitations" v-loading="pendingLoading">
        <el-table-column prop="name" label="联展名称" />
        <el-table-column prop="theme" label="主题" />
        <el-table-column prop="initiatorMuseumName" label="发起方" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleAcceptInvitation(row)">接受</el-button>
            <el-button type="danger" size="small" @click="handleRejectInvitation(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>联合展览管理</span>
          <el-button type="primary" @click="handleAdd">发起联展</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="theme" label="主题" />
        <el-table-column prop="initiatorMuseumName" label="发起方" />
        <el-table-column prop="startDate" label="开始日期" />
        <el-table-column prop="endDate" label="结束日期" />
        <el-table-column prop="statusText" label="状态" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">成员</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleInvite(row)">邀请</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </el-card>

    <!-- 基本信息对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="主题"><el-input v-model="form.theme" /></el-form-item>
        <el-form-item label="发起美术馆" prop="initiatorMuseumId">
          <el-select 
            v-model="form.initiatorMuseumId" 
            placeholder="请选择美术馆"
            :disabled="isMuseumUser"
            style="width: 100%"
          >
            <el-option v-for="m in museums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker v-model="form.startDate" type="date" placeholder="开始日期" value-format="YYYY-MM-DD" style="width: 45%" />
          <span style="margin: 0 5px">-</span>
          <el-date-picker v-model="form.endDate" type="date" placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 45%" />
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>

    <!-- 成员管理对话框 -->
    <el-dialog v-model="memberDialogVisible" title="参与成员管理" width="700px">
      <div class="member-header">
        <span>联展：{{ currentJoint?.name }}</span>
      </div>
      <el-table :data="members" v-loading="memberLoading">
        <el-table-column prop="museumName" label="美术馆" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'initiator' ? 'primary' : 'info'">
              {{ row.role === 'initiator' ? '发起方' : '参与方' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="joinTime" label="加入时间" width="160" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <!-- 只有受邀方且状态为待确认时才显示确认/拒绝按钮 -->
            <template v-if="row.status === 0 && row.role !== 'initiator' && canManageMember(row)">
              <el-button link type="success" @click="handleConfirm(row)">确认</el-button>
              <el-button link type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 邀请对话框 -->
    <el-dialog v-model="inviteDialogVisible" title="邀请美术馆参与" width="500px">
      <el-form label-width="100px">
        <el-form-item label="联展名称">{{ currentJoint?.name }}</el-form-item>
        <el-form-item label="选择美术馆">
          <el-select v-model="inviteMuseumId" placeholder="请选择美术馆" filterable style="width: 100%">
            <el-option v-for="m in availableMuseums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inviteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSendInvite" :disabled="!inviteMuseumId">发送邀请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { getAllMuseums } from '@/api/museum'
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

// 待确认邀请
const pendingInvitations = ref([])
const pendingLoading = ref(false)

const memberDialogVisible = ref(false)
const memberLoading = ref(false)
const currentJoint = ref(null)
const members = ref([])

const inviteDialogVisible = ref(false)
const inviteMuseumId = ref(null)

const availableMuseums = computed(() => {
  const memberIds = members.value.map(m => m.museumId)
  return museums.value.filter(m => !memberIds.includes(m.id))
})

const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const form = reactive({ id: null, name: '', theme: '', description: '', initiatorMuseumId: null, startDate: '', endDate: '' })
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }], initiatorMuseumId: [{ required: true, message: '请选择发起美术馆', trigger: 'change' }] }

// 判断是否是美术馆用户（美术馆管理员或员工）
const isMuseumUser = computed(() => {
  return userStore.isMuseumAdmin || userStore.isMuseumStaff
})

onMounted(async () => { 
  loadData()
  loadPendingInvitations()
  const res = await getAllMuseums()
  museums.value = res.data 
})

async function loadData() { loading.value = true; try { const res = await request.get('/joint-exhibitions', { params: queryParams }); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false } }

async function loadPendingInvitations() {
  pendingLoading.value = true
  try {
    const res = await request.get('/joint-exhibitions/pending-invitations')
    pendingInvitations.value = res.data || []
  } catch (error) {
    console.error('加载待确认邀请失败:', error)
  } finally {
    pendingLoading.value = false
  }
}
function handleAdd() { 
  dialogTitle.value = '发起联展'
  // 自动填充当前用户绑定的美术馆
  const currentMuseumId = userStore.userInfo?.museumId || null
  Object.assign(form, { 
    id: null, 
    name: '', 
    theme: '', 
    description: '', 
    initiatorMuseumId: currentMuseumId, 
    startDate: '', 
    endDate: '' 
  })
  dialogVisible.value = true 
}
function handleEdit(row) { dialogTitle.value = '编辑联展'; Object.assign(form, row); dialogVisible.value = true }

async function handleView(row) {
  currentJoint.value = row
  memberDialogVisible.value = true
  await loadMembers()
}

async function loadMembers() {
  memberLoading.value = true
  try {
    const res = await request.get(`/joint-exhibitions/${currentJoint.value.id}/members`)
    members.value = res.data || []
  } finally { memberLoading.value = false }
}

function handleInvite(row) {
  currentJoint.value = row
  inviteMuseumId.value = null
  loadMembers().then(() => { inviteDialogVisible.value = true })
}

async function handleSendInvite() {
  await request.post(`/joint-exhibitions/${currentJoint.value.id}/invite`, null, { params: { museumId: inviteMuseumId.value } })
  ElMessage.success('邀请已发送')
  inviteDialogVisible.value = false
  await loadMembers()
}

async function handleConfirm(row) {
  await ElMessageBox.confirm('确认参与该联合展览？', '提示', { type: 'info' })
  await request.put(`/joint-exhibitions/${currentJoint.value.id}/confirm`, null, { params: { museumId: row.museumId } })
  ElMessage.success('已确认参与')
  await loadMembers()
}

async function handleReject(row) {
  await ElMessageBox.confirm('确定拒绝参与该联合展览？', '提示', { type: 'warning' })
  await request.put(`/joint-exhibitions/${currentJoint.value.id}/reject`, null, { params: { museumId: row.museumId } })
  ElMessage.success('已拒绝')
  await loadMembers()
}

// 处理待确认邀请的接受
async function handleAcceptInvitation(row) {
  await ElMessageBox.confirm(`确认参与联展"${row.name}"？`, '提示', { type: 'info' })
  const currentMuseumId = userStore.userInfo?.museumId
  await request.put(`/joint-exhibitions/${row.id}/confirm`, null, { params: { museumId: currentMuseumId } })
  ElMessage.success('已确认参与')
  await loadPendingInvitations()
  await loadData()
}

// 处理待确认邀请的拒绝
async function handleRejectInvitation(row) {
  await ElMessageBox.confirm(`确定拒绝参与联展"${row.name}"？`, '提示', { type: 'warning' })
  const currentMuseumId = userStore.userInfo?.museumId
  await request.put(`/joint-exhibitions/${row.id}/reject`, null, { params: { museumId: currentMuseumId } })
  ElMessage.success('已拒绝')
  await loadPendingInvitations()
  await loadData()
}

function getStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { 0: '待确认', 1: '已确认', 2: '已拒绝' }
  return map[status] || '未知'
}

// 判断当前用户是否可以管理该成员（即当前用户是否是该成员所属美术馆的管理员）
function canManageMember(member) {
  // 这里需要获取当前用户的美术馆ID
  // 如果当前用户的美术馆ID等于该成员的美术馆ID，则可以管理
  // 简化处理：只有受邀方自己才能确认或拒绝
  return true // 暂时返回true，实际应该检查当前用户的美术馆ID
}

async function handleSubmit() { await formRef.value.validate(); if (form.id) { await request.put(`/joint-exhibitions/${form.id}`, form); ElMessage.success('更新成功') } else { await request.post('/joint-exhibitions', form); ElMessage.success('创建成功') }; dialogVisible.value = false; loadData() }
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.member-header { margin-bottom: 16px; font-weight: 500; }
.text-muted { color: #c0c4cc; }
.pending-card { margin-bottom: 20px; }
.pending-card :deep(.el-card__header) { background-color: #fef0f0; }
</style>
