import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { getToken } from '../auth/keycloak'
import { jsonResponse } from '../test/fixtures'
import { request } from './apiClient'

vi.mock('../auth/keycloak')

const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

afterEach(() => {
  vi.unstubAllGlobals()
})

function sentHeaders(): Headers {
  return new Headers(fetchMock.mock.calls[0]?.[1]?.headers)
}

test('shouldSendBearerTokenWhenLoggedIn', async () => {
  vi.mocked(getToken).mockResolvedValue('token-123')
  fetchMock.mockResolvedValue(jsonResponse({ id: 1 }))

  const body = await request('/api/orders/1')

  expect(body).toEqual({ id: 1 })
  expect(fetchMock.mock.calls[0][0]).toBe('/api/orders/1')
  expect(sentHeaders().get('Authorization')).toBe('Bearer token-123')
})

test('shouldOmitAuthorizationHeaderWhenNotLoggedIn', async () => {
  vi.mocked(getToken).mockResolvedValue(undefined)
  fetchMock.mockResolvedValue(jsonResponse([]))

  await request('/api/products')

  expect(fetchMock).toHaveBeenCalledOnce()
  expect(sentHeaders().has('Authorization')).toBe(false)
})

test('shouldThrowApiErrorWithDetailWhenResponseIsProblemDetail', async () => {
  fetchMock.mockResolvedValue(jsonResponse({ detail: 'Cart is empty' }, 400))

  const result = request('/api/orders')

  await expect(result).rejects.toMatchObject({ name: 'ApiError', status: 400, message: 'Cart is empty' })
})

test('shouldThrowApiErrorWhenErrorBodyIsEmpty', async () => {
  fetchMock.mockResolvedValue(new Response(null, { status: 401 }))

  const result = request('/api/orders')

  await expect(result).rejects.toMatchObject({ name: 'ApiError', status: 401, message: expect.stringMatching(/.+/) })
})
