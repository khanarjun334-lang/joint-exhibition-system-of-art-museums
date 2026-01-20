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
        <!-- 超级管理员才显示美术馆列 -->
        <el-table-column v-if="userStore.isSuperAdmin" prop="museumName" label="所属美术馆" />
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入艺术品名称" />
        </el-form-item>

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

        <el-form-item label="分类" prop="categoryId">
          <el-tree-select 
            v-model="form.categoryId" 
            :data="categories" 
            :props="{ label: 'name', value: 'id', children: 'children' }" 
            placeholder="请选择分类" 
            check-strictly 
            style="width:100%"
          />
        </el-form-item>

        <el-form-item label="艺术品图片">
          <div class="upload-area">
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :on-success="handleImageUploadSuccess"
              :on-remove="handleImageRemove"
              :file-list="fileList"
              list-type="picture-card"
              accept="image/*"
              multiple>
              <el-icon><Plus /></el-icon>
              <template #tip>
                <div class="upload-tip">
                  支持上传多张图片，上传后可选择其中一张作为封面
                </div>
              </template>
            </el-upload>
          </div>
          
          <div v-if="imagesList.length > 0" class="cover-selection">
            <div class="cover-label">选择封面图片：</div>
            <div class="cover-radio-group">
              <label 
                v-for="(img, index) in imagesList" 
                :key="index"
                class="cover-radio-item"
                :class="{ 'is-checked': coverImageIndex === index }"
                @click="coverImageIndex = index"
              >
                <div class="cover-option">
                  <img :src="img" :alt="`图片${index + 1}`" />
                  <div class="cover-badge" v-if="coverImageIndex === index">
                    <el-icon><Check /></el-icon> 封面
                  </div>
                </div>
              </label>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="作者">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>

        <el-form-item label="年代">
          <el-input v-model="form.era" placeholder="如：明代、19世纪" />
        </el-form-item>

        <el-form-item label="材质">
          <el-input v-model="form.material" placeholder="如：布面油画、青铜" />
        </el-form-item>

        <el-form-item label="尺寸">
          <div class="size-input-group">
            <el-input 
              v-model="form.width" 
              placeholder="宽度"
              style="width: 120px"
            >
              <template #append>cm</template>
            </el-input>
            <span class="size-separator">×</span>
            <el-input 
              v-model="form.height" 
              placeholder="高度"
              style="width: 120px"
            >
              <template #append>cm</template>
            </el-input>
          </div>
        </el-form-item>

        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入艺术品描述" />
        </el-form-item>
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
          <el-select v-model="loanForm.toMuseumId" placeholder="请选择借入美术馆" style="width: 100%">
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
import { ref, reactive, onMounted, computed } from 'vue'
import { getArtworkList, createArtwork, updateArtwork, deleteArtwork, loanArtwork, returnArtwork, getArtworkLoanHistory } from '@/api/artwork'
import { getAllMuseums } from '@/api/museum'
import { getCategoryTree } from '@/api/category'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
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

// 图片相关
const fileList = ref([])
const coverImageIndex = ref(0)
const imagesList = ref([])
const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const queryParams = reactive({ pageNum: 1, pageSize: 10, name: '', museumId: null })
const form = reactive({ 
  id: null, 
  name: '', 
  museumId: null, 
  categoryId: null, 
  author: '', 
  era: '', 
  material: '', 
  width: '',
  height: '',
  size: '', 
  description: '', 
  coverImage: '', 
  images: '',
  status: 1 
})
const rules = { 
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }], 
  museumId: [{ required: true, message: '请选择美术馆', trigger: 'change' }]
}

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

function resetQuery() { 
  queryParams.name = ''
  queryParams.museumId = null
  queryParams.pageNum = 1
  loadData() 
}

function handleAdd() { 
  dialogTitle.value = '新增艺术品'
  Object.assign(form, { 
    id: null, 
    name: '', 
    museumId: userStore.isSuperAdmin ? null : userStore.userInfo?.museumId, 
    categoryId: null, 
    author: '', 
    era: '', 
    material: '', 
    width: '',
    height: '',
    size: '', 
    description: '', 
    coverImage: '', 
    images: '',
    status: 1 
  })
  fileList.value = []
  imagesList.value = []
  coverImageIndex.value = 0
  dialogVisible.value = true 
}

function handleEdit(row) { 
  dialogTitle.value = '编辑艺术品'
  Object.assign(form, row)
  
  // 解析尺寸字段（如果是 "100 × 80" 格式）
  if (row.size && row.size.includes('×')) {
    const sizes = row.size.split('×').map(s => s.trim().replace(/[^\d.]/g, ''))
    form.width = sizes[0] || ''
    form.height = sizes[1] || ''
  } else {
    form.width = ''
    form.height = ''
  }
  
  // 解析 images JSON 并构建 fileList
  if (row.images) {
    try {
      const parsedImages = JSON.parse(row.images)
      imagesList.value = Array.isArray(parsedImages) ? parsedImages : []
      
      // 构建 fileList 用于 el-upload 显示
      fileList.value = imagesList.value.map((url, index) => ({
        name: `image-${index + 1}`,
        url: url,
        uid: Date.now() + index
      }))
      
      // 找到封面图片的索引
      if (row.coverImage) {
        const coverIndex = imagesList.value.indexOf(row.coverImage)
        coverImageIndex.value = coverIndex >= 0 ? coverIndex : 0
      } else {
        coverImageIndex.value = 0
      }
    } catch (e) {
      imagesList.value = []
      fileList.value = []
      coverImageIndex.value = 0
    }
  } else {
    imagesList.value = []
    fileList.value = []
    coverImageIndex.value = 0
  }
  
  dialogVisible.value = true 
}

// 图片上传成功
function handleImageUploadSuccess(res, file, fileListParam) {
  if (res.code === 200 && res.data) {
    imagesList.value.push(res.data)
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

// 移除图片
function handleImageRemove(file, fileListParam) {
  const index = fileListParam.findIndex(f => f.uid === file.uid)
  if (index >= 0 && index < imagesList.value.length) {
    imagesList.value.splice(index, 1)
    
    // 如果删除的是封面图片，重置封面索引
    if (coverImageIndex.value === index) {
      coverImageIndex.value = 0
    } else if (coverImageIndex.value > index) {
      coverImageIndex.value--
    }
  }
}

async function handleSubmit() {
  // 验证至少上传一张图片
  if (imagesList.value.length === 0) {
    ElMessage.warning('请至少上传一张图片')
    return
  }
  
  await formRef.value.validate()
  
  // 设置封面图片和图片列表
  form.coverImage = imagesList.value[coverImageIndex.value] || imagesList.value[0]
  form.images = JSON.stringify(imagesList.value)
  
  // 组合尺寸字段
  if (form.width && form.height) {
    form.size = `${form.width} × ${form.height} cm`
  } else if (form.width) {
    form.size = `${form.width} cm`
  } else if (form.height) {
    form.size = `${form.height} cm`
  } else {
    form.size = ''
  }
  
  if (form.id) { 
    await updateArtwork(form.id, form)
    ElMessage.success('更新成功') 
  } else { 
    await createArtwork(form)
    ElMessage.success('创建成功') 
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该艺术品吗？', '提示', { type: 'warning' })
  await deleteArtwork(row.id)
  ElMessage.success('删除成功')
  loadData()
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

<style scoped>
.card-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
}

.upload-area {
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.cover-selection {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.cover-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 12px;
}

.cover-radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.cover-radio-item {
  margin: 0;
  cursor: pointer;
  width: 120px;
}

.cover-option {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid #dcdfe6;
  transition: all 0.3s;
}

.cover-radio-item:hover .cover-option {
  border-color: #165dff;
}

.cover-radio-item.is-checked .cover-option {
  border-color: #165dff;
  box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.2);
}

.cover-option img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-badge {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(22, 93, 255, 0.9);
  color: white;
  padding: 4px 8px;
  font-size: 12px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.size-input-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.size-separator {
  font-size: 16px;
  color: #606266;
  font-weight: 500;
}
</style>
