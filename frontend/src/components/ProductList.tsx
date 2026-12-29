import { useState } from 'react'
import { formatPrice } from '../format'
import type { Product } from '../types'

interface ProductListProps {
  products: Product[]
  canOrder: boolean
  onAdd: (product: Product, quantity: number) => void
}

interface ProductRowProps extends Omit<ProductListProps, 'products'> {
  product: Product
}

function ProductRow({ product, canOrder, onAdd }: ProductRowProps) {
  const [quantityInput, setQuantityInput] = useState('1')
  const quantity = Number(quantityInput)
  const isValidQuantity = Number.isInteger(quantity) && quantity >= 1

  return (
    <li>
      <div>
        <h3>{product.name}</h3>
        <p>{product.description}</p>
      </div>
      <span>{formatPrice(product.price)}</span>
      <label>
        Menge
        <input
          type="number"
          min="1"
          step="1"
          value={quantityInput}
          onChange={(event) => setQuantityInput(event.target.value)}
        />
      </label>
      <button disabled={!canOrder || !isValidQuantity} onClick={() => onAdd(product, quantity)}>
        In den Warenkorb
      </button>
    </li>
  )
}

/** Shows the catalog. */
export function ProductList({ products, canOrder, onAdd }: ProductListProps) {
  return (
    <section>
      <h2>Produkte</h2>
      <ul>
        {products.map((product) => (
          <ProductRow key={product.id} product={product} canOrder={canOrder} onAdd={onAdd} />
        ))}
      </ul>
    </section>
  )
}
