export interface Story {
  id: number
  title: string
  type: string
  status: string
  stage: string
  pri: number
  estimate: number
  product: number
  project?: number
  assignedTo: string
  openedDate: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}
