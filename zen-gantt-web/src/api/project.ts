import request from './request'
import type { Project } from '@/types/project'

export const getProjectList = (params?: { type?: string; status?: string }) => {
  return request.get<Project[]>('/projects', { params })
}

export const getProjectDetail = (id: number) => {
  return request.get<Project>(`/projects/${id}`)
}
