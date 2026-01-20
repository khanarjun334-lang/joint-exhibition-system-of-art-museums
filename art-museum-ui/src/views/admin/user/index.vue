<template>
  <div class="user-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryParams.role" placeholder="请选择角色" clearable style="width: 200px">
            <el-option label="超级管理员" value="SUPER_ADMIN" />
            <el-option label="美术馆管理员" value="MUSEUM_ADMIN" />
            <el-option label="美术馆员工" value="MUSEUM_STAFF" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属美术馆">
          <el-select v-model="queryParams.museumId" placeholder="请选择美术馆" clearable style="width: 200px">
            <el-option v-for="museum in museums" :key="museum.id" :label="museum.name" :value="museum.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="150" />
        <el-table-column prop="museumName" label="所属美术馆" width="150">
          <template #default="{ row }">
            <el-tag v-if="row.museumName" type="info" size="small">{{ row.museumName }}</el-tag>
            <span v-else style="color: #999;">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'SUPER_ADMIN'" type="danger">超级管理员</el-tag>
            <el-tag v-else-if="row.role === 'MUSEUM_ADMIN'" type="warning">美术馆管理员</el-tag>
            <el-tag v-else-if="row.role === 'MUSEUM_STAFF'" type="info">美术馆员工</el-tag>
            <el-tag v-else type="success">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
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
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" @change="handleRoleChange" style="width: 100%">
            <el-option label="超级管理员" value="SUPER_ADMIN" />
            <el-option label="美术馆管理员" value="MUSEUM_ADMIN" />
            <el-option label="美术馆员工" value="MUSEUM_STAFF" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item 
          label="所属美术馆" 
          prop="museumId" 
          v-if="form.role === 'MUSEUM_ADMIN' || form.role === 'MUSEUM_STAFF'"
        >
          <el-select v-model="form.museumId" placeholder="请选择美术馆" style="width: 100%">
            <el-option v-for="museum in museums" :key="museum.id" :label="museum.name" :value="museum.id" />
          </el-select>
          <div style="margin-top: 4px; font-size: 12px; color: #999;">
            美术馆管理员和员工必须关联到一个美术馆
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, createUser, updateUser, deleteUser, updateUserStatus } from '@/api/user'
import { getMuseumList } from '@/api/museum'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const museums = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  role: '',
  museumId: null
})

const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  role: 'USER',
  museumId: null
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  museumId: [
    { 
      required: true, 
      message: '请选择所属美术馆', 
      trigger: 'change',
      validator: (rule, value, callback) => {
        if ((form.role === 'MUSEUM_ADMIN' || form.role === 'MUSEUM_STAFF') && !value) {
          callback(new Error('美术馆管理员和员工必须关联美术馆'))
        } else {
          callback()
        }
      }
    }
  ]
}

onMounted(() => {
  loadData()
  loadMuseums()
})

async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadMuseums() {
  try {
    const res = await getMuseumList({ pageNum: 1, pageSize: 100 })
    museums.value = res.data.records || []
  } catch (err) {
    console.error('Failed to load museums:', err)
  }
}

function resetQuery() {
  queryParams.username = ''
  queryParams.role = ''
  queryParams.museumId = null
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增用户'
  Object.assign(form, { 
    id: null, 
    username: '', 
    password: '', 
    nickname: '', 
    email: '', 
    phone: '', 
    role: 'USER',
    museumId: null
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑用户'
  Object.assign(form, { ...row, password: '' })
  dialogVisible.value = true
}

function handleRoleChange(role) {
  // 如果切换到普通用户或超级管理员，清除美术馆关联
  if (role === 'USER' || role === 'SUPER_ADMIN') {
    form.museumId = null
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  
  // 如果是普通用户或超级管理员，确保 museumId 为 null
  if (form.role === 'USER' || form.role === 'SUPER_ADMIN') {
    form.museumId = null
  }
  
  if (form.id) {
    await updateUser(form.id, form)
    ElMessage.success('更新成功')
  } else {
    await createUser(form)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该用户吗？', '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleStatusChange(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, newStatus)
  ElMessage.success('状态更新成功')
  loadData()
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
