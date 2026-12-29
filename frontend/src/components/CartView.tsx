import type { Cart, Product } from '../types'

interface CartViewProps {
  cart: Cart
  products: Product[]
  isOrdering: boolean
  onRemove: (productId: number) => void
  onOrder: () => void
}

/**
 * Shows the cart of the customer.
 * AK3, tests: CartView.test.tsx
 */
export function CartView({ cart, products, isOrdering, onRemove, onOrder }: CartViewProps) {
  // TODO: Show product name, quantity and lineTotal of every item, the name comes from products.
  // TODO: Show the total of the cart with two decimal places.
  // TODO: Show a button "Entfernen" for every item that calls onRemove with its productId.
  // TODO: Show a button "Bestellen" that calls onOrder.
  // TODO: Edge case: show "Der Warenkorb ist leer." if the cart has no items.
  // TODO: Edge case: disable the button "Bestellen" if the cart is empty or isOrdering is true.
  return null
}
