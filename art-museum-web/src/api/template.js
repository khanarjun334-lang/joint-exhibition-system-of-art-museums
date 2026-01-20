import request from '@/utils/request'

// 分页查询模板
export function getTemplateList(params) {
  return request.get('/templates', { params })
}

// 按类型获取模板列表
export function getTemplatesByType(type) {
  return request.get('/templates/list', { params: { type } })
}

// 获取模板详情
export function getTemplateById(id) {
  return request.get(`/templates/${id}`)
}

// 创建模板
export function createTemplate(data) {
  return request.post('/templates', data)
}

// 更新模板
export function updateTemplate(data) {
  return request.put('/templates', data)
}

// 删除模板
export function deleteTemplate(id) {
  return request.delete(`/templates/${id}`)
}
