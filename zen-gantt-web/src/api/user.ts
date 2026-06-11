import request from './request'

export interface User {
  id: number
  account: string
  realname: string
  role: string
}

export const getUserList = () => {
  return request.get<User[]>('/users')
}
