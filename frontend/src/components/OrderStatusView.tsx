import { useEffect, useRef } from 'react'
import { formatPrice } from '../format'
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

/** Shows an order and its current status. */
export function OrderStatusView({ initialOrder, onCompleted }: OrderStatusViewProps) {
  const { order, error, timedOut } = useOrderStatus(initialOrder)
  const isCompletionReported = useRef(false)

  useEffect(() => {
    const isCompleted = order.status === 'BESTAETIGT' || order.status === 'ABGELEHNT'
    if (isCompleted && !isCompletionReported.current) {
      isCompletionReported.current = true
      onCompleted(order)
    }
  }, [order, onCompleted])

  return (
    <section>
      <h2>Bestellung {order.id}</h2>
      <p>Total: {formatPrice(order.total)}</p>
      <p>Status: {STATUS_LABELS[order.status]}</p>
      {error && <p role="alert">Der Status konnte nicht geladen werden: {error}</p>}
      {timedOut && <p role="alert">Die Bestellung ist noch nicht verarbeitet. Bitte warte noch etwas.</p>}
    </section>
  )
}
