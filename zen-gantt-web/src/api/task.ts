import request from './request'
import type { Task, PageResult } from '@/types/task'

export interface TaskQueryParams {
  page?: number
  size?: number
  projectId?: number
  storyId?: number
  status?: string
  type?: string
  pri?: number
  assignedTo?: string
  keyword?: string
  deadlineStart?: string
  deadlineEnd?: string
}

export interface BoardData {
  wait: Task[]
  doing: Task[]
  done: Task[]
  pause: Task[]
  cancel: Task[]
  closed: Task[]
}

export const getTaskList = (params?: TaskQueryParams) => {
  return request.get<PageResult<Task>>('/tasks', { params })
}

export const getTaskDetail = (id: number) => {
  return request.get<Task>(`/tasks/${id}`)
}

export const getTaskBoard = (projectId?: number) => {
  return request.get<BoardData>('/tasks/board', { params: { projectId } })
}
