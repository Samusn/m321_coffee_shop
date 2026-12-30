import { act, renderHook } from '@testing-library/react'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { getOrder } from '../api/orderApi'
import { orderWithStatus } from '../test/fixtures'
import { POLL_INTERVAL_MS, POLL_TIMEOUT_MS, useOrderStatus } from './useOrderStatus'

vi.mock('../api/orderApi')

const newOrder = orderWithStatus('NEU')

beforeEach(() => {
  vi.useFakeTimers()
  vi.mocked(getOrder).mockReset()
})

afterEach(() => {
  vi.useRealTimers()
})

/** Advances one interval at a time so that React can render after every poll. */
async function advance(milliseconds: number): Promise<void> {
  for (let elapsed = 0; elapsed < milliseconds; elapsed += POLL_INTERVAL_MS) {
    await act(() => vi.advanceTimersByTimeAsync(POLL_INTERVAL_MS))
  }
}

test.each(['BESTAETIGT', 'ABGELEHNT'] as const)('shouldStopPollingWhenStatusIs %s', async (status) => {
  vi.mocked(getOrder).mockResolvedValue(orderWithStatus(status))
  const { result } = renderHook(() => useOrderStatus(newOrder))

  await advance(5 * POLL_INTERVAL_MS)

  expect(result.current.order.status).toBe(status)
  expect(getOrder).toHaveBeenCalledOnce()
})

test('shouldReportTimeoutWhenStatusStaysNew', async () => {
  vi.mocked(getOrder).mockResolvedValue(newOrder)
  const { result } = renderHook(() => useOrderStatus(newOrder))

  await advance(POLL_TIMEOUT_MS + POLL_INTERVAL_MS)
  const callsAtTimeout = vi.mocked(getOrder).mock.calls.length
  await advance(5 * POLL_INTERVAL_MS)

  expect(result.current.timedOut).toBe(true)
  expect(getOrder).toHaveBeenCalledTimes(callsAtTimeout)
})

test('shouldStopPollingWhenUnmounted', async () => {
  vi.mocked(getOrder).mockResolvedValue(newOrder)
  const { unmount } = renderHook(() => useOrderStatus(newOrder))
  await advance(POLL_INTERVAL_MS)

  unmount()
  await advance(5 * POLL_INTERVAL_MS)

  expect(getOrder).toHaveBeenCalledOnce()
})
