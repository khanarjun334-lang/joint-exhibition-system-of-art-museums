<template>
  <div class="artwork-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>艺术品管理</span>
          <el-button type="primary" @click="handleAdd">新增艺术品</el-button>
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
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="museumName" label="所属美术馆" />
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleLoan(row)" v-if="row.status !== 2">借出</el-button>
            <el-button link type="success" @click="handleReturn(row)" v-if="row.status === 2">归还</el-button>
            <el-button link type="info" @click="handleLoanHistory(row)">借出记录</el-button>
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
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="美术馆" prop="museumId">
          <el-select v-model="form.museumId" placeholder="请选择美术馆">
            <el-option v-for="m in museums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-tree-select v-model="form.categoryId" :data="categories" :props="{ label: 'name', value: 'id', children: 'children' }" placeholder="请选择分类" check-strictly />
        </el-form-item>
        <el-form-item label="作者"><el-input v-model="form.author" /></el-form-item>
        <el-form-item label="年代"><el-input v-model="form.era" /></el-form-item>
        <el-form-item label="材质"><el-input v-model="form.material" /></el-form-item>
        <el-form-item label="尺寸"><el-input v-model="form.size" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 借出对话框 -->
    <el-dialog v-model="loanDialogVisible" title="艺术品借出" width="500px">
      <el-form :model="loanForm" label-width="120px">
        <el-form-item label="借入美术馆" required>
          <el-select v-model="loanForm.toMuseumId" placeholder="请选择借入美术馆">
            <el-option v-for="m in museums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计归还日期" required>
          <el-date-picker v-model="loanForm.expectedReturnDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="loanForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="loanDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLoan">确定借出</el-button>
      </template>
    </el-dialog>

    <!-- 借出历史对话框 -->
    <el-dialog v-model="loanHistoryDialogVisible" title="借出历史" width="800px">
      <el-table :data="loanHistory" max-height="400">
        <el-table-column prop="fromMuseumName" label="借出美术馆" />
        <el-table-column prop="toMuseumName" label="借入美术馆" />
        <el-table-column prop="loanDate" label="借出日期" />
        <el-table-column prop="expectedReturnDate" label="预计归还" />
        <el-table-column prop="returnDate" label="实际归还" />
        <el-table-column prop="statusText" label="状态" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getArtworkList, createArtwork, updateArtwork, deleteArtwork, loanArtwork, returnArtwork, getArtworkLoanHistory } from '@/api/artwork'
import { getAllMuseums } from '@/api/museum'
import { getCategoryTree } from '@/api/category'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const museums = ref([])
const categories = ref([])
const loanDialogVisible = ref(false)
const loanHistoryDialogVisible = ref(false)
const currentArtwork = ref(null)
const loanHistory = ref([])
const loanForm = reactive({ toMuseumId: null, exhibitionId: null, expectedReturnDate: '', remark: '' })

const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '' })
const form = reactive({ id: null, name: '', museumId: null, categoryId: null, author: '', era: '', material: '', size: '', description: '', coverImage: '', status: 1 })
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }], museumId: [{ required: true, message: '请选择美术馆', trigger: 'change' }] }

onMounted(async () => {
  loadData()
  const [musRes, catRes] = await Promise.all([getAllMuseums(), getCategoryTree()])
  museums.value = musRes.data
  categories.value = catRes.data
})

async function loadData() {
  loading.value = true
  try {
    const res = await getArtworkList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() { queryParams.name = ''; queryParams.pageNum = 1; loadData() }
function handleAdd() { dialogTitle.value = '新增艺术品'; Object.assign(form, { id: null, name: '', museumId: null, categoryId: null, author: '', era: '', material: '', size: '', description: '', coverImage: '', status: 1 }); dialogVisible.value = true }
function handleEdit(row) { dialogTitle.value = '编辑艺术品'; Object.assign(form, row); dialogVisible.value = true }

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) { await updateArtwork(form.id, form); ElMessage.success('更新成功') }
  else { await createArtwork(form); ElMessage.success('创建成功') }
  dialogVisible.value = false; loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该艺术品吗？', '提示', { type: 'warning' })
  await deleteArtwork(row.id); ElMessage.success('删除成功'); loadData()
}

function handleLoan(row) {
  currentArtwork.value = row
  Object.assign(loanForm, { toMuseumId: null, exhibitionId: null, expectedReturnDate: '', remark: '' })
  loanDialogVisible.value = true
}

async function submitLoan() {
  if (!loanForm.toMuseumId || !loanForm.expectedReturnDate) {
    ElMessage.warning('请填写借入美术馆和预计归还日期')
    return
  }
  await loanArtwork(currentArtwork.value.id, loanForm)
  ElMessage.success('借出成功')
  loanDialogVisible.value = false
  loadData()
}

async function handleReturn(row) {
  await ElMessageBox.confirm('确定归还该艺术品吗？', '提示', { type: 'warning' })
  await returnArtwork(row.id)
  ElMessage.success('归还成功')
  loadData()
}

async function handleLoanHistory(row) {
  currentArtwork.value = row
  const res = await getArtworkLoanHistory(row.id)
  loanHistory.value = res.data || []
  loanHistoryDialogVisible.value = true
}
</script>

<style scoped>.card-header { display: flex; justify-content: space-between; align-items: center; }</style>
