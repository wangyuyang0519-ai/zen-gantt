import request from './request'
import type { Product } from '@/types/project'

export const getProductList = () => {
  return request.get<Product[]>('/products')
}

export const getProductDetail = (id: number) => {
  return request.get<Product>(`/products/${id}`)
}
