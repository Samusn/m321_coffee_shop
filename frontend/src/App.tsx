import { useEffect, useState } from 'react'
import { addItem, getCart, removeItem } from './api/cartApi'
import { createOrder } from './api/orderApi'
import { getProducts } from './api/productApi'
import { getCustomerId, initAuth, login, logout } from './auth/keycloak'
import { CartView } from './components/CartView'
import { OrderStatusView } from './components/OrderStatusView'
import { ProductList } from './components/ProductList'
import type { Cart, Order, Product } from './types'

const CART_RELOAD_ATTEMPTS = 5
const CART_RELOAD_DELAY_MS = 500

/**
 * Connects login, catalog, cart and order.
 * AK1 and AK3, tests: App.test.tsx
 */
export function App() {
  const [customerId, setCustomerId] = useState<string>()
  const [products, setProducts] = useState<Product[]>([])
  const [cart, setCart] = useState<Cart>()
  const [order, setOrder] = useState<Order>()
  const [isOrdering, setIsOrdering] = useState(false)
  const [errorMessage, setErrorMessage] = useState<string>()

  useEffect(() => {
    // TODO: Load the products and show them, even if nobody is logged in.
    // TODO: Initialise the login and, if the user is logged in, set customerId and load the cart.
    // TODO: Edge case: set errorMessage if loading fails.
  }, [])

  async function handleAdd(product: Product, quantity: number): Promise<void> {
    // TODO: Add the product to the cart of the customer and show the updated cart.
    // TODO: Edge case: set errorMessage if adding fails.
  }

  async function handleRemove(productId: number): Promise<void> {
    // TODO: Remove the product from the cart and load the cart again.
    // TODO: Edge case: set errorMessage if removing fails.
  }

  async function handleOrder(): Promise<void> {
    // TODO: Place the order and show it, isOrdering is true while the request is running.
    // TODO: Remove an old errorMessage before ordering.
    // TODO: Edge case: set errorMessage if ordering fails.
  }

  async function handleOrderCompleted(completedOrder: Order): Promise<void> {
    // TODO: Load the products and the cart again.
    // TODO: Edge case: the cart is emptied with a delay, so after a confirmed order load it again until it is empty.
    // TODO: Edge case: stop after CART_RELOAD_ATTEMPTS attempts and wait CART_RELOAD_DELAY_MS between them.
  }

  return (
    <>
      <header>
        <h1>Coffee-Shop</h1>
        {customerId ? (
          <button onClick={() => void logout()}>Abmelden</button>
        ) : (
          <button onClick={() => void login()}>Anmelden</button>
        )}
      </header>
      <main>
        {errorMessage && <p role="alert">{errorMessage}</p>}
        <ProductList
          products={products}
          canOrder={customerId !== undefined}
          onAdd={(product, quantity) => void handleAdd(product, quantity)}
        />
        {cart && (
          <CartView
            cart={cart}
            products={products}
            isOrdering={isOrdering}
            onRemove={(productId) => void handleRemove(productId)}
            onOrder={() => void handleOrder()}
          />
        )}
        {order && (
          <OrderStatusView
            key={order.id}
            initialOrder={order}
            onCompleted={(completedOrder) => void handleOrderCompleted(completedOrder)}
          />
        )}
      </main>
    </>
  )
}
