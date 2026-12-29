import { useEffect, useState } from 'react'
import { addItem, getCart, removeItem } from './api/cartApi'
import { createOrder } from './api/orderApi'
import { getProducts } from './api/productApi'
import { getCustomerId, initAuth, login, logout } from './auth/keycloak'
import { CartView } from './components/CartView'
import { OrderStatusView } from './components/OrderStatusView'
import { ProductList } from './components/ProductList'
import { toErrorMessage } from './format'
import type { Cart, Order, Product } from './types'

const CART_RELOAD_ATTEMPTS = 5
const CART_RELOAD_DELAY_MS = 500

/** Connects login, catalog, cart and order. */
export function App() {
  const [customerId, setCustomerId] = useState<string>()
  const [products, setProducts] = useState<Product[]>([])
  const [cart, setCart] = useState<Cart>()
  const [order, setOrder] = useState<Order>()
  const [isOrdering, setIsOrdering] = useState(false)
  const [errorMessage, setErrorMessage] = useState<string>()

  useEffect(() => {
    void runWithErrorMessage(async () => setProducts(await getProducts()))
    void runWithErrorMessage(async () => {
      const isLoggedIn = await initAuth()
      const loggedInCustomerId = getCustomerId()
      if (isLoggedIn && loggedInCustomerId) {
        setCustomerId(loggedInCustomerId)
        setCart(await getCart(loggedInCustomerId))
      }
    })
  }, [])

  async function runWithErrorMessage(action: () => Promise<void>): Promise<void> {
    try {
      await action()
    } catch (error) {
      setErrorMessage(toErrorMessage(error))
    }
  }

  async function handleAdd(product: Product, quantity: number): Promise<void> {
    if (!customerId) {
      return
    }
    setErrorMessage(undefined)
    await runWithErrorMessage(async () => setCart(await addItem(customerId, product, quantity)))
  }

  async function handleRemove(productId: number): Promise<void> {
    if (!customerId) {
      return
    }
    setErrorMessage(undefined)
    await runWithErrorMessage(async () => {
      await removeItem(customerId, productId)
      setCart(await getCart(customerId))
    })
  }

  async function handleOrder(): Promise<void> {
    if (!customerId) {
      return
    }
    setErrorMessage(undefined)
    setIsOrdering(true)
    await runWithErrorMessage(async () => setOrder(await createOrder(customerId)))
    setIsOrdering(false)
  }

  async function handleOrderCompleted(completedOrder: Order): Promise<void> {
    await runWithErrorMessage(async () => {
      setProducts(await getProducts())
      await reloadCart(completedOrder)
    })
  }

  /** Reloads the cart, several times after a confirmed order because it is emptied with a delay. */
  async function reloadCart({ customerId: orderCustomerId, status }: Order): Promise<void> {
    for (let attempt = 1; attempt <= CART_RELOAD_ATTEMPTS; attempt++) {
      const reloadedCart = await getCart(orderCustomerId)
      setCart(reloadedCart)
      if (status !== 'BESTAETIGT' || reloadedCart.items.length === 0) {
        return
      }
      await new Promise((resolve) => setTimeout(resolve, CART_RELOAD_DELAY_MS))
    }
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
