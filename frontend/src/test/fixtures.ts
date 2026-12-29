import type { Cart, Order, OrderStatus, Product } from '../types'

export const espresso: Product = {
  id: 7,
  name: 'Espresso',
  description: 'Kurz und stark',
  price: 4.5,
  stock: 10,
}

export const emptyCart: Cart = { customerId: 'user-1', items: [], total: 0 }

export const filledCart: Cart = {
  customerId: 'user-1',
  items: [{ productId: 7, quantity: 2, unitPrice: 4.5, lineTotal: 9 }],
  total: 9,
}

export function orderWithStatus(status: OrderStatus): Order {
  return {
    id: 42,
    customerId: 'user-1',
    status,
    createdAt: '2026-12-29T12:00:00Z',
    items: filledCart.items,
    total: 9,
  }
}

export function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}
