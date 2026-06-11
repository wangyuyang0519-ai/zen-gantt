export interface Task {
  id: number
  name: string
  type: string
  status: string
  pri: number
  estimate: number
  consumed: number
  left: number
  project: number
  story: number
  assignedTo: string
  deadline: string
  estStarted: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
