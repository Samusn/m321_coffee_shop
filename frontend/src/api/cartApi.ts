import type { Cart, Product } from '../types'
import { request } from './apiClient'

/** Loads the cart of the customer. */
export async function getCart(customerId: string): Promise<Cart> {
  // TODO: Load the cart from /api/carts/{customerId} with request.
  return { customerId, items: [], total: 0 }
}

/**
 * Adds a product to the cart.
 * AK3, tests: cartApi.test.ts
 *
 * @returns the updated cart
 */
export async function addItem(customerId: string, product: Product, quantity: number): Promise<Cart> {
  // TODO: Post productId, quantity and unitPrice as JSON to /api/carts/{customerId}/items with request.
  return { customerId, items: [], total: 0 }
}

/** Removes a product from the cart. */
export async function removeItem(customerId: string, productId: number): Promise<void> {
  // TODO: Delete /api/carts/{customerId}/items/{productId} with request.
}
