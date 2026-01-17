<template>
  <div class="banner-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>轮播图管理</span>
          <el-button type="primary" @click="handleAdd">新增轮播图</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="位置">
          <el-select v-model="queryParams.position" placeholder="全部" clearable>
            <el-option label="首页" value="home" />
            <el-option label="用户首页" value="user" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="预览" width="200">
          <template #default="{ row }">
            <img :src="row.image" style="width:180px;height:80px;object-fit:cover;border-radius:4px" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="position" label="位置" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.position === 'home' ? '首页' : '用户首页' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="统计" width="120">
          <template #default="{ row }">
            <div style="font-size:12px">
              <div>浏览: {{ row.viewCount || 0 }}</div>
              <div>点击: {{ row.clickCount || 0 }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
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

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" placeholder="请输入副标题" />
        </el-form-item>
        
        <el-form-item label="图片" prop="image">
          <div class="image-upload-wrapper">
            <el-input v-model="form.image" placeholder="图片URL" style="flex:1" />
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="(res) => form.image = res.data"
              accept="image/*">
              <el-button type="primary">上传图片</el-button>
            </el-upload>
          </div>
          <img v-if="form.image" :src="form.image" style="width:100%;max-height:200px;object-fit:cover;margin-top:8px;border-radius:4px" />
        </el-form-item>

        <el-form-item label="移动端图片">
          <div class="image-upload-wrapper">
            <el-input v-model="form.mobileImage" placeholder="移动端图片URL（可选）" style="flex:1" />
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="(res) => form.mobileImage = res.data"
              accept="image/*">
              <el-button type="primary">上传图片</el-button>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="链接类型" prop="linkType">
          <el-select v-model="form.linkType" placeholder="请选择链接类型">
            <el-option label="新闻" value="news" />
            <el-option label="展览" value="exhibition" />
            <el-option label="艺术品" value="artwork" />
            <el-option label="美术馆" value="museum" />
            <el-option label="外部链接" value="external" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="form.linkType !== 'external'" label="关联ID">
          <el-input v-model.number="form.linkId" type="number" placeholder="请输入关联ID" />
        </el-form-item>

        <el-form-item v-if="form.linkType === 'external'" label="外部链接">
          <el-input v-model="form.linkUrl" placeholder="请输入外部链接URL" />
        </el-form-item>

        <el-form-item label="展示位置" prop="position">
          <el-radio-group v-model="form.position">
            <el-radio label="home">首页</el-radio>
            <el-radio label="user">用户首页</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
          <span style="margin-left:8px;font-size:12px;color:#999">数字越大越靠前</span>
        </el-form-item>

        <el-form-item label="背景颜色">
          <el-color-picker v-model="form.backgroundColor" />
        </el-form-item>

        <el-form-item label="文字颜色">
          <el-color-picker v-model="form.textColor" />
        </el-form-item>

        <el-form-item label="按钮文字">
          <el-input v-model="form.buttonText" placeholder="如：立即探索" />
        </el-form-item>

        <el-form-item label="按钮颜色">
          <el-color-picker v-model="form.buttonColor" />
        </el-form-item>

        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>

        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
import { getBannerList, createBanner, updateBanner, deleteBanner } from '@/api/banner'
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

const queryParams = reactive({ pageNum: 1, pageSize: 10, position: null, status: null })
const form = reactive({
  id: null,
  title: '',
  subtitle: '',
  image: '',
  mobileImage: '',
  linkType: 'exhibition',
  linkId: null,
  linkUrl: '',
  position: 'home',
  sortOrder: 0,
  backgroundColor: '#1a1a2e',
  textColor: '#FFFFFF',
  buttonText: '立即探索',
  buttonColor: '#165dff',
  startTime: null,
  endTime: null,
  status: 1
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  image: [{ required: true, message: '请上传图片', trigger: 'blur' }],
  linkType: [{ required: true, message: '请选择链接类型', trigger: 'change' }],
  position: [{ required: true, message: '请选择展示位置', trigger: 'change' }]
}

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await getBannerList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.position = null
  queryParams.status = null
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增轮播图'
  Object.assign(form, {
    id: null,
    title: '',
    subtitle: '',
    image: '',
    mobileImage: '',
    linkType: 'exhibition',
    linkId: null,
    linkUrl: '',
    position: 'home',
    sortOrder: 0,
    backgroundColor: '#1a1a2e',
    textColor: '#FFFFFF',
    buttonText: '立即探索',
    buttonColor: '#165dff',
    startTime: null,
    endTime: null,
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑轮播图'
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await updateBanner(form.id, form)
    ElMessage.success('更新成功')
  } else {
    await createBanner(form)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该轮播图吗？', '提示', { type: 'warning' })
  await deleteBanner(row.id)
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
