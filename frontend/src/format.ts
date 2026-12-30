/** Formats an amount in Swiss francs. */
export function formatPrice(amount: number): string {
  return `CHF ${amount.toFixed(2)}`
}

/** Returns the message of an error, or a fallback for unknown errors. */
export function toErrorMessage(error: unknown): string {
  return error instanceof Error && error.message ? error.message : 'Ein unbekannter Fehler ist aufgetreten.'
}
