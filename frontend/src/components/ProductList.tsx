import { useState } from 'react'
import type { Product } from '../types'

interface ProductListProps {
  products: Product[]
  canOrder: boolean
  onAdd: (product: Product, quantity: number) => void
}

/**
 * Shows the catalog.
 * AK3, tests: ProductList.test.tsx
 */
export function ProductList({ products, canOrder, onAdd }: ProductListProps) {
  // TODO: Show name, description and price of every product.
  // TODO: Show a number input labelled "Menge" with start value 1 and a button "In den Warenkorb" for every product.
  // TODO: Call onAdd with the product and the entered quantity when the button is clicked.
  // TODO: Edge case: disable the button if canOrder is false or the quantity is not a whole number of at least 1.
  return null
}
