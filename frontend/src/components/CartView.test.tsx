import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test, vi } from 'vitest'
import { emptyCart, espresso, filledCart } from '../test/fixtures'
import type { Cart } from '../types'
import { CartView } from './CartView'

function renderCart(cart: Cart) {
  const onRemove = vi.fn()
  const onOrder = vi.fn()
  const { container } = render(
    <CartView cart={cart} products={[espresso]} isOrdering={false} onRemove={onRemove} onOrder={onOrder} />,
  )
  return { container, onRemove, onOrder }
}

test('shouldShowItemsAndTotalWhenCartHasItems', () => {
  const { container } = renderCart(filledCart)

  expect(container).toHaveTextContent('Espresso')
  expect(container).toHaveTextContent('9.00')
})

test('shouldDisableOrderButtonWhenCartIsEmpty', () => {
  renderCart(emptyCart)

  expect(screen.getByText('Der Warenkorb ist leer.')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Bestellen' })).toBeDisabled()
})

test('shouldCallOnRemoveWhenRemoveIsClicked', async () => {
  const { onRemove } = renderCart(filledCart)

  await userEvent.click(screen.getByRole('button', { name: 'Entfernen' }))

  expect(onRemove).toHaveBeenCalledExactlyOnceWith(7)
})
