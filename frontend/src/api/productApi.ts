import type { Product } from '../types'
import { request } from './apiClient'

/** Loads all products. */
export function getProducts(): Promise<Product[]> {
  return request('/api/products')
}
