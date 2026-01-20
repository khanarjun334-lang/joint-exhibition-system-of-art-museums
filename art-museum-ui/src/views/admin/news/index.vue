<template>
  <div class="news-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>新闻管理</span>
          <el-button type="primary" @click="handleAdd">新增新闻</el-button>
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
        <el-form-item label="分类">
          <el-select v-model="queryParams.category" placeholder="全部" clearable style="width: 200px">
            <el-option label="新品上线" value="新品上线" />
            <el-option label="展览预告" value="展览预告" />
            <el-option label="活动通知" value="活动通知" />
            <el-option label="馆内动态" value="馆内动态" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 200px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="标题/副标题/摘要" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="封面" width="120">
          <template #default="{ row }">
            <img v-if="row.coverImage" :src="row.coverImage" style="width:100px;height:60px;object-fit:cover;border-radius:4px" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标记" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isTop === 1" type="danger" size="small">置顶</el-tag>
            <el-tag v-if="row.isFeatured === 1" type="warning" size="small">精选</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'info' : 'danger'">
              {{ row.status === 1 ? '已发布' : row.status === 0 ? '草稿' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" v-if="row.status !== 1" @click="handlePublish(row)">发布</el-button>
            <el-button link type="warning" v-if="row.status === 1" @click="handleUnpublish(row)">下架</el-button>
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" placeholder="请输入副标题" />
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

        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="请输入摘要" />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" placeholder="请输入内容（支持HTML）" />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="新品上线" value="新品上线" />
            <el-option label="展览预告" value="展览预告" />
            <el-option label="活动通知" value="活动通知" />
            <el-option label="馆内动态" value="馆内动态" />
          </el-select>
        </el-form-item>

        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，如：梵高,星月夜,后印象派" />
        </el-form-item>

        <el-form-item label="作者">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>

        <!-- 超级管理员才显示美术馆选择器 -->
        <el-form-item v-if="userStore.isSuperAdmin" label="关联美术馆">
          <el-select v-model="form.museumId" placeholder="请选择美术馆" clearable filterable style="width:100%">
            <el-option v-for="m in museums" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        
        <!-- 美术馆管理员/员工：显示当前美术馆（只读） -->
        <el-form-item v-else label="关联美术馆">
          <el-input :value="userStore.userInfo?.museumName || '当前美术馆'" disabled />
        </el-form-item>

        <el-form-item label="关联展览">
          <el-select v-model="form.exhibitionId" placeholder="请选择展览" clearable filterable style="width: 100%">
            <el-option v-for="e in exhibitions" :key="e.id" :label="e.name" :value="e.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="关联艺术品">
          <el-select v-model="form.artworkId" placeholder="请选择艺术品" clearable filterable style="width: 100%">
            <el-option v-for="a in artworks" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="精选">
          <el-switch v-model="form.isFeatured" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { getNewsList, createNews, updateNews, deleteNews, publishNews, unpublishNews } from '@/api/news'
import { getAllMuseums } from '@/api/museum'
import { getPublishedExhibitions } from '@/api/exhibition'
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
const exhibitions = ref([])
const artworks = ref([])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const queryParams = reactive({ pageNum: 1, pageSize: 10, category: null, status: null, keyword: '', museumId: null })
const form = reactive({
  id: null,
  title: '',
  subtitle: '',
  coverImage: '',
  summary: '',
  content: '',
  category: '新品上线',
  tags: '',
  author: '',
  museumId: null,
  exhibitionId: null,
  artworkId: null,
  isFeatured: 0,
  isTop: 0,
  status: 0
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  coverImage: [{ required: true, message: '请上传封面图片', trigger: 'blur' }],
  summary: [{ required: true, message: '请输入摘要', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

onMounted(async () => {
  loadData()
  const [musRes, exRes, artRes] = await Promise.all([
    getAllMuseums(),
    getPublishedExhibitions({ pageNum: 1, pageSize: 1000 }),
    getArtworkList({ pageNum: 1, pageSize: 1000 })
  ])
  museums.value = musRes.data || []
  exhibitions.value = exRes.data.records || []
  artworks.value = artRes.data.records || []
})

async function loadData() {
  loading.value = true
  try {
    const res = await getNewsList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.category = null
  queryParams.status = null
  queryParams.keyword = ''
  queryParams.museumId = null
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增新闻'
  Object.assign(form, {
    id: null,
    title: '',
    subtitle: '',
    coverImage: '',
    summary: '',
    content: '',
    category: '新品上线',
    tags: '',
    author: '',
    museumId: userStore.isSuperAdmin ? null : userStore.userInfo?.museumId,
    exhibitionId: null,
    artworkId: null,
    isFeatured: 0,
    isTop: 0,
    status: 0
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑新闻'
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await updateNews(form.id, form)
    ElMessage.success('更新成功')
  } else {
    await createNews(form)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handlePublish(row) {
  await publishNews(row.id)
  ElMessage.success('发布成功')
  loadData()
}

async function handleUnpublish(row) {
  await unpublishNews(row.id)
  ElMessage.success('已下架')
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该新闻吗？', '提示', { type: 'warning' })
  await deleteNews(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.image-upload-wrapper {
  display: flex;
  gap: 8px;
  width: 100%;
}
</style>
