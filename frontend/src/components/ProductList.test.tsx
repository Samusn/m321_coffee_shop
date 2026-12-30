import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test, vi } from 'vitest'
import { espresso } from '../test/fixtures'
import { ProductList } from './ProductList'

test('shouldCallOnAddWithQuantityWhenButtonIsClicked', async () => {
  const onAdd = vi.fn()
  render(<ProductList products={[espresso]} canOrder onAdd={onAdd} />)

  await userEvent.clear(screen.getByLabelText('Menge'))
  await userEvent.type(screen.getByLabelText('Menge'), '3')
  await userEvent.click(screen.getByRole('button', { name: 'In den Warenkorb' }))

  expect(onAdd).toHaveBeenCalledExactlyOnceWith(espresso, 3)
})

test.each(['0', '-1'])('shouldDisableButtonWhenQuantityIs %s', async (quantity) => {
  render(<ProductList products={[espresso]} canOrder onAdd={vi.fn()} />)

  await userEvent.clear(screen.getByLabelText('Menge'))
  await userEvent.type(screen.getByLabelText('Menge'), quantity)

  expect(screen.getByRole('button', { name: 'In den Warenkorb' })).toBeDisabled()
})
