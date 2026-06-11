import request from './request'
import type { Story, PageResult } from '@/types/story'

export interface StoryQueryParams {
  page?: number
  size?: number
  productId?: number
  projectId?: number
  status?: string
  stage?: string
  pri?: number
  assignedTo?: string
  keyword?: string
  startDate?: string
  endDate?: string
}

export const getStoryList = (params?: StoryQueryParams) => {
  return request.get<PageResult<Story>>('/stories', { params })
}

export const getStoryDetail = (id: number) => {
  return request.get<Story>(`/stories/${id}`)
}

export const getStoryStatistics = () => {
  return request.get('/stories/statistics/overview')
}
