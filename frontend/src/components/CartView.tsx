import { formatPrice } from '../format'
import type { Cart, Product } from '../types'

interface CartViewProps {
  cart: Cart
  products: Product[]
  isOrdering: boolean
  onRemove: (productId: number) => void
  onOrder: () => void
}

/** Shows the cart of the customer. */
export function CartView({ cart, products, isOrdering, onRemove, onOrder }: CartViewProps) {
  const isEmpty = cart.items.length === 0

  function productName(productId: number): string {
    return products.find((product) => product.id === productId)?.name ?? `Produkt ${productId}`
  }

  return (
    <section>
      <h2>Warenkorb</h2>
      {isEmpty ? (
        <p>Der Warenkorb ist leer.</p>
      ) : (
        <ul>
          {cart.items.map((item) => (
            <li key={item.productId}>
              <span>
                {item.quantity} × {productName(item.productId)}
              </span>
              <span>{formatPrice(item.lineTotal)}</span>
              <button onClick={() => onRemove(item.productId)}>Entfernen</button>
            </li>
          ))}
        </ul>
      )}
      <p>Total: {formatPrice(cart.total)}</p>
      <button disabled={isEmpty || isOrdering} onClick={onOrder}>
        Bestellen
      </button>
    </section>
  )
}
