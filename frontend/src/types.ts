export interface Product {
  id: number
  name: string
  description: string | null
  price: number
  stock: number
}

export interface CartItem {
  productId: number
  quantity: number
  unitPrice: number
  lineTotal: number
}

export interface Cart {
  customerId: string
  items: CartItem[]
  total: number
}

export type OrderStatus = 'NEU' | 'BESTAETIGT' | 'ABGELEHNT' | 'IN_ZUBEREITUNG' | 'ABGESCHLOSSEN'

export type OrderItem = CartItem

export interface Order {
  id: number
  customerId: string
  status: OrderStatus
  createdAt: string
  items: OrderItem[]
  total: number
}
