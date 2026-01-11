<template>
  <div class="artwork-content-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>艺术品内容管理 (CMS)</span>
          <el-button type="primary" @click="handleAdd">新增内容</el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" @submit.prevent="loadData">
        <el-form-item label="艺术品">
          <el-select v-model="queryParams.artworkId" placeholder="全部" clearable filterable>
            <el-option v-for="a in artworks" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select v-model="queryParams.published" placeholder="全部" clearable>
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="artworkName" label="艺术品" />
        <el-table-column prop="templateName" label="使用模板" />
        <el-table-column prop="artistName" label="关联艺术家" />
        <el-table-column prop="published" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.published === 1 ? 'success' : 'warning'">
              {{ row.published === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleEditContent(row)">编辑内容</el-button>
            <el-button link type="info" @click="handlePreview(row)">预览</el-button>
            <el-button link :type="row.published === 1 ? 'warning' : 'success'" @click="handlePublish(row)">
              {{ row.published === 1 ? '取消发布' : '发布' }}
            </el-button>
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

    <!-- 基本信息对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="艺术品" prop="artworkId">
          <el-select v-model="form.artworkId" placeholder="请选择艺术品" filterable>
            <el-option v-for="a in artworks" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="页面模板" prop="templateId">
          <el-select v-model="form.templateId" placeholder="请选择模板">
            <el-option v-for="t in templates" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联艺术家">
          <el-select v-model="form.artistId" placeholder="请选择艺术家" clearable filterable>
            <el-option v-for="a in artists" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 内容编辑对话框（带实时预览） -->
    <el-dialog v-model="contentDialogVisible" title="编辑内容" width="95%" top="2vh" :close-on-click-modal="false">
      <div class="content-editor-wrapper">
        <div class="editor-panel">
          <div v-if="currentTemplate" class="template-info">
            <el-tag>{{ currentTemplate.name }}</el-tag>
            <span class="desc">{{ currentTemplate.description }}</span>
          </div>
          <el-form label-width="100px" class="dynamic-form">
            <template v-for="field in schemaFields" :key="field.key">
              <el-form-item v-if="field.type === 'text'" :label="field.label" :required="field.required">
                <el-input v-model="contentData[field.key]" />
              </el-form-item>
              <el-form-item v-else-if="field.type === 'textarea'" :label="field.label" :required="field.required">
                <el-input v-model="contentData[field.key]" type="textarea" :rows="3" />
              </el-form-item>
              <el-form-item v-else-if="field.type === 'richtext'" :label="field.label" :required="field.required">
                <el-input v-model="contentData[field.key]" type="textarea" :rows="4" placeholder="支持HTML格式" />
              </el-form-item>
              <el-form-item v-else-if="field.type === 'image'" :label="field.label" :required="field.required">
                <div class="image-upload-wrapper">
                  <el-input v-model="contentData[field.key]" placeholder="图片URL" style="flex:1" />
                  <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                    :on-success="(res) => handleUploadSuccess(res, field.key)" accept="image/*">
                    <el-button type="primary" size="small">上传</el-button>
                  </el-upload>
                </div>
                <img v-if="contentData[field.key]" :src="contentData[field.key]" class="preview-img" />
              </el-form-item>
              <el-form-item v-else-if="field.type === 'imageList'" :label="field.label">
                <div class="image-list-wrapper">
                  <el-input v-model="contentData[field.key]" type="textarea" :rows="3" placeholder="多个图片URL，每行一个" />
                  <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                    :on-success="(res) => handleUploadSuccessAppend(res, field.key)" accept="image/*">
                    <el-button type="primary" size="small" style="margin-top:8px">添加图片</el-button>
                  </el-upload>
                </div>
              </el-form-item>
              <el-form-item v-else-if="field.type === 'video'" :label="field.label">
                <div class="image-upload-wrapper">
                  <el-input v-model="contentData[field.key]" placeholder="视频URL" style="flex:1" />
                  <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false"
                    :on-success="(res) => handleUploadSuccess(res, field.key)" accept="video/*">
                    <el-button type="primary" size="small">上传</el-button>
                  </el-upload>
                </div>
              </el-form-item>
              <el-form-item v-else-if="field.type === 'timeline'" :label="field.label">
                <el-input v-model="contentData[field.key]" type="textarea" :rows="5" placeholder='[{"time":"1889","title":"创作","desc":"..."}]' />
              </el-form-item>
              <el-form-item v-else-if="field.type === 'sections'" :label="field.label">
                <el-input v-model="contentData[field.key]" type="textarea" :rows="5" placeholder='[{"title":"标题","content":"内容","image":"图片URL"}]' />
              </el-form-item>
            </template>
          </el-form>
        </div>
        <div class="preview-panel">
          <div class="preview-header">
            <span>实时预览</span>
            <el-tag size="small" type="info">{{ currentTemplate?.name || '未选择模板' }}</el-tag>
          </div>
          <div class="preview-content">
            <ContentPreview :template-code="currentTemplate?.code || ''" :data="contentData" :artwork="currentArtwork" :artist="currentArtist" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="contentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveContent">保存内容</el-button>
      </template>
    </el-dialog>

    <!-- 全屏预览对话框 -->
    <el-dialog v-model="previewDialogVisible" title="页面预览" width="80%" top="5vh">
      <div class="fullscreen-preview">
        <ContentPreview :template-code="previewTemplate?.code || ''" :data="previewData" :artwork="previewArtwork" :artist="previewArtist" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getArtworkContentList, createArtworkContent, updateArtworkContent, deleteArtworkContent, publishArtworkContent, unpublishArtworkContent } from '@/api/artworkContent'
import { getTemplatesByType } from '@/api/template'
import { getAllArtists } from '@/api/artist'
import { getArtworkList } from '@/api/artwork'
import { getToken } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import ContentPreview from './ContentPreview.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const contentDialogVisible = ref(false)
const previewDialogVisible = ref(false)
const currentTemplate = ref(null)
const schemaFields = ref([])
const contentData = ref({})
const currentContentId = ref(null)
const currentArtwork = ref(null)
const currentArtist = ref(null)
const previewTemplate = ref(null)
const previewData = ref({})
const previewArtwork = ref(null)
const previewArtist = ref(null)

const artworks = ref([])
const templates = ref([])
const artists = ref([])

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${getToken()}` }))

const queryParams = reactive({ pageNum: 1, pageSize: 10, artworkId: null, published: null })
const form = reactive({ id: null, artworkId: null, templateId: null, artistId: null, contentData: '' })
const rules = {
  artworkId: [{ required: true, message: '请选择艺术品', trigger: 'change' }],
  templateId: [{ required: true, message: '请选择模板', trigger: 'change' }]
}

onMounted(async () => {
  loadData()
  const [artRes, tplRes, artistRes] = await Promise.all([
    getArtworkList({ pageNum: 1, pageSize: 1000 }),
    getTemplatesByType('artwork'),
    getAllArtists()
  ])
  artworks.value = artRes.data.records || []
  templates.value = tplRes.data || []
  artists.value = artistRes.data || []
})

async function loadData() {
  loading.value = true
  try {
    const res = await getArtworkContentList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function resetQuery() { queryParams.artworkId = null; queryParams.published = null; queryParams.pageNum = 1; loadData() }
function handleAdd() { dialogTitle.value = '新增内容'; Object.assign(form, { id: null, artworkId: null, templateId: null, artistId: null, contentData: '' }); dialogVisible.value = true }
function handleEdit(row) { dialogTitle.value = '编辑内容'; Object.assign(form, { id: row.id, artworkId: row.artworkId, templateId: row.templateId, artistId: row.artistId, contentData: row.contentData }); dialogVisible.value = true }

async function handleEditContent(row) {
  currentContentId.value = row.id
  const tpl = templates.value.find(t => t.id === row.templateId)
  if (!tpl) { ElMessage.error('模板不存在'); return }
  currentTemplate.value = tpl
  try { const schema = JSON.parse(tpl.fieldSchema || '{"fields":[]}'); schemaFields.value = schema.fields || [] } catch (e) { schemaFields.value = [] }
  try { contentData.value = JSON.parse(row.contentData || '{}') } catch (e) { contentData.value = {} }
  currentArtwork.value = artworks.value.find(a => a.id === row.artworkId) || null
  currentArtist.value = row.artistId ? artists.value.find(a => a.id === row.artistId) || null : null
  contentDialogVisible.value = true
}

async function handlePreview(row) {
  previewTemplate.value = templates.value.find(t => t.id === row.templateId) || null
  try { previewData.value = JSON.parse(row.contentData || '{}') } catch (e) { previewData.value = {} }
  previewArtwork.value = artworks.value.find(a => a.id === row.artworkId) || null
  previewArtist.value = row.artistId ? artists.value.find(a => a.id === row.artistId) || null : null
  previewDialogVisible.value = true
}

function handleUploadSuccess(res, fieldKey) {
  if (res.code === 200 && res.data) { contentData.value[fieldKey] = res.data; ElMessage.success('上传成功') }
  else { ElMessage.error(res.message || '上传失败') }
}

function handleUploadSuccessAppend(res, fieldKey) {
  if (res.code === 200 && res.data) {
    const current = contentData.value[fieldKey] || ''
    contentData.value[fieldKey] = current ? current + '\n' + res.data : res.data
    ElMessage.success('上传成功')
  } else { ElMessage.error(res.message || '上传失败') }
}

async function handleSaveContent() {
  await updateArtworkContent({ id: currentContentId.value, contentData: JSON.stringify(contentData.value) })
  ElMessage.success('保存成功'); contentDialogVisible.value = false; loadData()
}

async function handleSubmit() {
  await formRef.value.validate()
  const data = { ...form, contentData: form.contentData || '{}' }
  if (form.id) { await updateArtworkContent(data); ElMessage.success('更新成功') }
  else { await createArtworkContent(data); ElMessage.success('创建成功') }
  dialogVisible.value = false; loadData()
}

async function handlePublish(row) {
  if (row.published === 1) { await unpublishArtworkContent(row.id); ElMessage.success('已取消发布') }
  else { await publishArtworkContent(row.id); ElMessage.success('发布成功') }
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该内容吗？', '提示', { type: 'warning' })
  await deleteArtworkContent(row.id); ElMessage.success('删除成功'); loadData()
}
</script>

<style scoped lang="scss">
.card-header { display: flex; justify-content: space-between; align-items: center; }
.content-editor-wrapper { display: flex; gap: 20px; height: 70vh; }
.editor-panel { flex: 1; overflow-y: auto; padding-right: 10px;
  .template-info { margin-bottom: 16px; display: flex; align-items: center; gap: 12px; .desc { color: #909399; font-size: 13px; } }
}
.preview-panel { flex: 1; border: 1px solid #e4e7ed; border-radius: 8px; overflow: hidden; display: flex; flex-direction: column;
  .preview-header { padding: 12px 16px; background: #f5f7fa; border-bottom: 1px solid #e4e7ed; display: flex; justify-content: space-between; align-items: center; font-weight: 500; }
  .preview-content { flex: 1; overflow-y: auto; background: #fafafa; }
}
.image-upload-wrapper { display: flex; gap: 8px; width: 100%; }
.image-list-wrapper { width: 100%; }
.preview-img { max-width: 200px; max-height: 120px; margin-top: 8px; border-radius: 4px; }
.fullscreen-preview { max-height: 70vh; overflow-y: auto; }
</style>
