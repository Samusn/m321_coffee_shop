import { useEffect, useState } from 'react'
import { getOrder } from '../api/orderApi'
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
 * AK3, tests: useOrderStatus.test.ts
 *
 * @param initialOrder the order right after it was placed
 * @returns the latest order and whether the polling failed or timed out
 */
export function useOrderStatus(initialOrder: Order): OrderStatusResult {
  // TODO: Keep the latest order, the error message and the timeout flag in state.
  // TODO: Load the order with getOrder every POLL_INTERVAL_MS while its status is NEU, the first time after one interval.
  // TODO: Stop as soon as the status is no longer NEU.
  // TODO: Edge case: stop and set timedOut if the status is still NEU after POLL_TIMEOUT_MS.
  // TODO: Edge case: stop and set error if loading fails.
  // TODO: Edge case: stop when the component is removed from the page.
  return { order: initialOrder, timedOut: false }
}
