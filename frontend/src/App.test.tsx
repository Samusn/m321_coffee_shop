import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { App } from './App'
import { getCustomerId, initAuth } from './auth/keycloak'
import { emptyCart, espresso, filledCart, jsonResponse, orderWithStatus } from './test/fixtures'
import type { OrderStatus } from './types'

vi.mock('./auth/keycloak')

const WAIT = { timeout: 4_000 }

/** Simulates the gateway: the order gets its final status after it was placed. */
function stubGateway(finalStatus: OrderStatus, orderResponse = jsonResponse(orderWithStatus('NEU'), 201)): void {
  let isOrderProcessed = false
  vi.stubGlobal('fetch', async (path: string, options?: RequestInit) => {
    switch (`${options?.method ?? 'GET'} ${path}`) {
      case 'GET /api/products':
        return jsonResponse([espresso])
      case 'GET /api/carts/user-1':
        return jsonResponse(isOrderProcessed && finalStatus === 'BESTAETIGT' ? emptyCart : filledCart)
      case 'POST /api/orders':
        return orderResponse
      case 'GET /api/orders/42':
        isOrderProcessed = true
        return jsonResponse(orderWithStatus(finalStatus))
      default:
        return new Response(null, { status: 404 })
    }
  })
}

beforeEach(() => {
  vi.mocked(initAuth).mockResolvedValue(true)
  vi.mocked(getCustomerId).mockReturnValue('user-1')
})

afterEach(() => {
  vi.unstubAllGlobals()
})

test('shouldShowProductsAndLoginButtonWhenNotLoggedIn', async () => {
  vi.mocked(initAuth).mockResolvedValue(false)
  vi.mocked(getCustomerId).mockReturnValue(undefined)
  stubGateway('BESTAETIGT')

  render(<App />)

  expect(await screen.findByText('Espresso')).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Anmelden' })).toBeInTheDocument()
})

test('shouldShowConfirmedOrderAndEmptyCartWhenStockIsReserved', async () => {
  stubGateway('BESTAETIGT')
  render(<App />)

  await userEvent.click(await screen.findByRole('button', { name: 'Bestellen' }))

  expect(await screen.findByText('Angenommen', { exact: false }, WAIT)).toBeInTheDocument()
  expect(await screen.findByText('Der Warenkorb ist leer.', {}, WAIT)).toBeInTheDocument()
})

test('shouldShowRejectedOrderAndKeepCartWhenStockIsRejected', async () => {
  stubGateway('ABGELEHNT')
  render(<App />)

  await userEvent.click(await screen.findByRole('button', { name: 'Bestellen' }))

  expect(await screen.findByText('Abgelehnt', { exact: false }, WAIT)).toBeInTheDocument()
  expect(screen.getByRole('button', { name: 'Entfernen' })).toBeInTheDocument()
})

test('shouldShowErrorWhenCartServiceIsUnavailable', async () => {
  stubGateway('NEU', jsonResponse({ detail: 'Cart service is unavailable' }, 503))
  render(<App />)

  await userEvent.click(await screen.findByRole('button', { name: 'Bestellen' }))

  expect(await screen.findByRole('alert')).toHaveTextContent('Cart service is unavailable')
})
