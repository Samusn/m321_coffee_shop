import { useEffect, useState } from 'react'
import { getOrder } from '../api/orderApi'
import { toErrorMessage } from '../format'
import type { Order } from '../types'

export const POLL_INTERVAL_MS = 1_000
export const POLL_TIMEOUT_MS = 30_000

export interface OrderStatusResult {
  order: Order
  error?: string
  timedOut: boolean
}

/**
 * Reloads an order until it is confirmed or rejected.
 *
 * @param initialOrder the order right after it was placed
 * @returns the latest order and whether the polling failed or timed out
 */
export function useOrderStatus(initialOrder: Order): OrderStatusResult {
  const [order, setOrder] = useState(initialOrder)
  const [error, setError] = useState<string>()
  const [timedOut, setTimedOut] = useState(false)

  useEffect(() => {
    if (initialOrder.status !== 'NEU') {
      return
    }

    let isActive = true
    let pollTimer = setTimeout(poll, POLL_INTERVAL_MS)
    const timeoutTimer = setTimeout(() => {
      stop()
      setTimedOut(true)
    }, POLL_TIMEOUT_MS)

    function stop(): void {
      isActive = false
      clearTimeout(pollTimer)
      clearTimeout(timeoutTimer)
    }

    async function poll(): Promise<void> {
      try {
        const latestOrder = await getOrder(initialOrder.id)
        if (!isActive) {
          return
        }
        setOrder(latestOrder)
        if (latestOrder.status === 'NEU') {
          pollTimer = setTimeout(poll, POLL_INTERVAL_MS)
        } else {
          stop()
        }
      } catch (cause) {
        if (isActive) {
          stop()
          setError(toErrorMessage(cause))
        }
      }
    }

    return stop
  }, [initialOrder])

  return { order, error, timedOut }
}
