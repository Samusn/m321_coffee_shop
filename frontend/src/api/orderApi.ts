import type { Order } from '../types'
import { request } from './apiClient'

/** Places an order from the cart of the customer. */
export async function createOrder(customerId: string): Promise<Order> {
  // TODO: Post the customerId as JSON to /api/orders with request.
  throw new Error('TODO')
}

/** Loads an order. */
export async function getOrder(id: number): Promise<Order> {
  // TODO: Load the order from /api/orders/{id} with request.
  throw new Error('TODO')
}
