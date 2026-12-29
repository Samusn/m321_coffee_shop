import { afterEach, expect, test, vi } from 'vitest'
import { espresso, filledCart, jsonResponse } from '../test/fixtures'
import { addItem } from './cartApi'

vi.mock('../auth/keycloak')

afterEach(() => {
  vi.unstubAllGlobals()
})

test('shouldPostProductAndQuantityWhenItemIsAdded', async () => {
  const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(jsonResponse(filledCart))
  vi.stubGlobal('fetch', fetchMock)

  const cart = await addItem('user-1', espresso, 2)

  expect(cart).toEqual(filledCart)
  const [path, options] = fetchMock.mock.calls[0]
  expect(path).toBe('/api/carts/user-1/items')
  expect(options?.method).toBe('POST')
  expect(JSON.parse(String(options?.body))).toEqual({ productId: 7, quantity: 2, unitPrice: 4.5 })
})
