import request from './request'

export interface GanttNode {
  id: string
  type: string
  name: string
  start: string
  end: string
  progress: number
  status: string
  assignedTo: string
  estimate: number
  consumed: number
  left: number
  taskType?: string        // 禅道任务类型: develui/devel/test/...
  children?: GanttNode[]
  dependencies?: string[]
  open?: boolean
}

export interface GanttData {
  project: {
    id: number
    name: string
    begin: string
    end: string
  }
  timeRange: {
    start: string
    end: string
  }
  nodes: GanttNode[]
}

export const getProjectGantt = (
  projectId: number,
  storyAssignee?: string[],
  taskAssignee?: string[]
) => {
  const params = new URLSearchParams()
  if (storyAssignee && storyAssignee.length > 0) {
    storyAssignee.forEach(v => params.append('storyAssignee', v))
  }
  if (taskAssignee && taskAssignee.length > 0) {
    taskAssignee.forEach(v => params.append('taskAssignee', v))
  }
  const query = params.toString()
  return request.get<GanttData>(`/gantt/projects/${projectId}${query ? '?' + query : ''}`)
}
