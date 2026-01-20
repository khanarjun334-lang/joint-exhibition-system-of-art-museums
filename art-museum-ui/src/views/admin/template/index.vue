<template>
  <div class="template-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>页面模板管理</span>
          <el-button type="primary" @click="handleAdd">新增模板</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="模板名称">
          <el-input v-model="queryParams.keyword" placeholder="请输入名称" clearable />
        </el-form-item>
        <el-form-item label="模板类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable style="width: 200px">
            <el-option label="艺术品" value="artwork" />
            <el-option label="展览" value="exhibition" />
            <el-option label="艺术家" value="artist" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="模板名称" />
        <el-table-column prop="code" label="模板编码" width="120" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ typeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleViewSchema(row)">字段配置</el-button>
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="模板编码" prop="code">
          <el-input v-model="form.code" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="模板类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="艺术品" value="artwork" />
            <el-option label="展览" value="exhibition" />
            <el-option label="艺术家" value="artist" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 字段配置对话框 -->
    <el-dialog v-model="schemaDialogVisible" title="字段配置(JSON Schema)" width="700px">
      <el-input v-model="schemaJson" type="textarea" :rows="15" placeholder="请输入JSON Schema配置" />
      <div class="schema-tip">
        <p>字段类型说明：text-单行文本, textarea-多行文本, richtext-富文本, image-图片, imageList-图片列表, video-视频, timeline-时间线, sections-段落列表</p>
      </div>
      <template #footer>
        <el-button @click="schemaDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveSchema">保存配置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTemplateList, createTemplate, updateTemplate, deleteTemplate } from '@/api/template'
import { ElMessage, ElMessageBox } from 'element-plus'

const typeMap = { artwork: '艺术品', exhibition: '展览', artist: '艺术家' }
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const schemaDialogVisible = ref(false)
const schemaJson = ref('')
const currentSchemaRow = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', type: '' })
const form = reactive({ id: null, name: '', code: '', type: 'artwork', description: '', fieldSchema: '', status: 1, sort: 0 })
const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入模板编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择模板类型', trigger: 'change' }]
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getTemplateList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryParams.keyword = ''
  queryParams.type = ''
  queryParams.pageNum = 1
  loadData()
}

function handleAdd() {
  dialogTitle.value = '新增模板'
  Object.assign(form, { id: null, name: '', code: '', type: 'artwork', description: '', fieldSchema: '', status: 1, sort: 0 })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑模板'
  Object.assign(form, row)
  dialogVisible.value = true
}

function handleViewSchema(row) {
  currentSchemaRow.value = row
  schemaJson.value = row.fieldSchema || '{"fields":[]}'
  try {
    schemaJson.value = JSON.stringify(JSON.parse(schemaJson.value), null, 2)
  } catch (e) {}
  schemaDialogVisible.value = true
}

async function handleSaveSchema() {
  try {
    JSON.parse(schemaJson.value)
  } catch (e) {
    ElMessage.error('JSON格式不正确')
    return
  }
  await updateTemplate({ ...currentSchemaRow.value, fieldSchema: schemaJson.value })
  ElMessage.success('保存成功')
  schemaDialogVisible.value = false
  loadData()
}

async function handleSubmit() {
  await formRef.value.validate()
  if (form.id) {
    await updateTemplate(form)
    ElMessage.success('更新成功')
  } else {
    await createTemplate(form)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该模板吗？', '提示', { type: 'warning' })
  await deleteTemplate(row.id)
  ElMessage.success('删除成功')
  loadData()
}
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.schema-tip { margin-top: 12px; padding: 12px; background: #f5f7fa; border-radius: 4px; font-size: 12px; color: #909399; }
</style>
