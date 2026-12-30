import type { Order } from '../types'
import { request } from './apiClient'

/** Places an order from the cart of the customer. */
export function createOrder(customerId: string): Promise<Order> {
  return request('/api/orders', { method: 'POST', body: JSON.stringify({ customerId }) })
}

/** Loads an order. */
export function getOrder(id: number): Promise<Order> {
  return request(`/api/orders/${id}`)
}
