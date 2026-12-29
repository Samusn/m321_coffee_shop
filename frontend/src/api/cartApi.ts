import type { Cart, Product } from '../types'
import { request } from './apiClient'

/** Loads the cart of the customer. */
export function getCart(customerId: string): Promise<Cart> {
  return request(`/api/carts/${customerId}`)
}

/**
 * Adds a product to the cart.
 *
 * @returns the updated cart
 */
export function addItem(customerId: string, product: Product, quantity: number): Promise<Cart> {
  return request(`/api/carts/${customerId}/items`, {
    method: 'POST',
    body: JSON.stringify({ productId: product.id, quantity, unitPrice: product.price }),
  })
}

/** Removes a product from the cart. */
export function removeItem(customerId: string, productId: number): Promise<void> {
  return request(`/api/carts/${customerId}/items/${productId}`, { method: 'DELETE' })
}
