import { useEffect } from 'react'
import { useOrderStatus } from '../hooks/useOrderStatus'
import type { Order, OrderStatus } from '../types'

const STATUS_LABELS: Record<OrderStatus, string> = {
  NEU: 'Wird verarbeitet',
  BESTAETIGT: 'Angenommen',
  ABGELEHNT: 'Abgelehnt',
  IN_ZUBEREITUNG: 'In Zubereitung',
  ABGESCHLOSSEN: 'Abgeschlossen',
}

interface OrderStatusViewProps {
  initialOrder: Order
  onCompleted: (order: Order) => void
}

/**
 * Shows an order and its current status.
 * AK3, tests: App.test.tsx
 */
export function OrderStatusView({ initialOrder, onCompleted }: OrderStatusViewProps) {
  // TODO: Get the latest order from useOrderStatus and show its id, its total and the matching text of STATUS_LABELS.
  // TODO: Call onCompleted with the order as soon as its status is BESTAETIGT or ABGELEHNT.
  // TODO: Edge case: call onCompleted only once per order, even if the component renders again.
  // TODO: Edge case: show a message if the polling failed or timed out.
  return null
}
