import request from './request'

export interface ReleaseDoc {
  id: number
  docNo: string
  title: string
  version: string
  publishStatus: string
  planPublishDate: string
  actualPublishDate: string
  publisher: string
  creator: string
  createdAt: string
  updatedAt: string
}

export interface ReleaseDocDetail extends ReleaseDoc {
  zentaoProjectId: number
  zentaoExecutionId: number
  zentaoProductId: number
  publishType: string
  contentJson: string
  storyIds: string
  taskIds: string
  sections: ReleaseSection[]
  factories: ReleaseFactory[]
  merges: ReleaseCodeMerge[]
  dbScripts: ReleaseDbScript[]
  middlewareConfigs: ReleaseMiddlewareConfig[]
}

export interface ReleaseSection {
  id: number
  sectionNo: string
  sectionTitle: string
  parentSectionNo: string
  isStandard: number
  isCustom: number
  owner: string
  contentType: string
  contentJson: string
  scriptContent: string
  scriptType: string
  remark: string
  execStatus: string
  execResult: string
  execTime: string
  sortOrder: number
}

export interface ReleaseFactory {
  id: number
  factoryName: string
  currentVersion: string
  publishStatus: string
  planPublishTime: string
  actualPublishTime: string
  remark: string
  sortOrder: number
}

export interface ReleaseCodeMerge {
  id: number
  mergeType: string
  appName: string
  mergeOwner: string
  mergeStatus: string
  apiPackStatus: string
  gitBranch: string
  gitCommit: string
  remark: string
  sortOrder: number
}

export interface ReleaseDbScript {
  id: number
  scriptType: string
  dbName: string
  dbEnv: string
  scriptContent: string
  validateStatus: string
  validateMessage: string
  validatedAt: string
  execStatus: string
  sortOrder: number
}

export interface ReleaseMiddlewareConfig {
  id: number
  configType: string
  configSubtype: string
  configName: string
  configValue: string
  targetFactory: string
  execStatus: string
  sortOrder: number
}

export interface ReleaseTemplate {
  id: number
  templateName: string
  templateVersion: string
  sectionsJson: string
  isDefault: number
  isSystem: number
  createdBy: string
  createdAt: string
}

export interface SqlValidateResult {
  valid: boolean
  message: string
  statementCount: number
}

// 发布文档 API
export const releaseApi = {
  // 列表
  list: (params?: any) => request.get('/releases', { params }),
  
  // 详情
  detail: (id: number) => request.get(`/releases/${id}`),
  
  // 创建
  create: (data: any) => request.post('/releases', data),
  
  // 更新
  update: (id: number, data: any) => request.put(`/releases/${id}`, data),
  
  // 删除
  delete: (id: number) => request.delete(`/releases/${id}`),
  
  // 发布
  publish: (id: number) => request.post(`/releases/${id}/publish`),
  
  // 回滚
  rollback: (id: number) => request.post(`/releases/${id}/rollback`),
}

// 章节 API
export const sectionApi = {
  list: (docId: number) => request.get(`/releases/${docId}/sections`),
  add: (docId: number, data: any) => request.post(`/releases/${docId}/sections`, data),
  update: (docId: number, sectionNo: string, data: any) => request.put(`/releases/${docId}/sections/${sectionNo}`, data),
  delete: (docId: number, sectionNo: string) => request.delete(`/releases/${docId}/sections/${sectionNo}`),
  exec: (docId: number, sectionNo: string, status: string, result?: string) => 
    request.post(`/releases/${docId}/sections/${sectionNo}/exec`, null, { params: { status, result } }),
}

// 工厂 API
export const factoryApi = {
  list: (docId: number) => request.get(`/releases/${docId}/factories`),
  add: (docId: number, data: any) => request.post(`/releases/${docId}/factories`, data),
  update: (docId: number, factoryId: number, data: any) => request.put(`/releases/${docId}/factories/${factoryId}`, data),
  delete: (docId: number, factoryId: number) => request.delete(`/releases/${docId}/factories/${factoryId}`),
}

// 代码合并 API
export const mergeApi = {
  list: (docId: number) => request.get(`/releases/${docId}/merges`),
  add: (docId: number, data: any) => request.post(`/releases/${docId}/merges`, data),
  update: (docId: number, mergeId: number, data: any) => request.put(`/releases/${docId}/merges/${mergeId}`, data),
  delete: (docId: number, mergeId: number) => request.delete(`/releases/${docId}/merges/${mergeId}`),
}

// 数据库脚本 API
export const dbScriptApi = {
  list: (docId: number) => request.get(`/releases/${docId}/db-scripts`),
  add: (docId: number, data: any) => request.post(`/releases/${docId}/db-scripts`, data),
  update: (docId: number, scriptId: number, data: any) => request.put(`/releases/${docId}/db-scripts/${scriptId}`, data),
  delete: (docId: number, scriptId: number) => request.delete(`/releases/${docId}/db-scripts/${scriptId}`),
  validate: (docId: number, scriptId: number) => request.post(`/releases/${docId}/db-scripts/${scriptId}/validate`),
}

// 中间件配置 API
export const middlewareApi = {
  list: (docId: number) => request.get(`/releases/${docId}/middleware-configs`),
  add: (docId: number, data: any) => request.post(`/releases/${docId}/middleware-configs`, data),
  update: (docId: number, configId: number, data: any) => request.put(`/releases/${docId}/middleware-configs/${configId}`, data),
  delete: (docId: number, configId: number) => request.delete(`/releases/${docId}/middleware-configs/${configId}`),
}

// 模板 API
export const templateApi = {
  list: () => request.get('/release-templates'),
  detail: (id: number) => request.get(`/release-templates/${id}`),
  create: (data: any) => request.post('/release-templates', data),
  update: (id: number, data: any) => request.put(`/release-templates/${id}`, data),
  delete: (id: number) => request.delete(`/release-templates/${id}`),
  apply: (id: number, data: any) => request.post(`/release-templates/${id}/apply`, data),
}
