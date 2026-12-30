import { getToken } from '../auth/keycloak'

/** Error response of the gateway or a service. */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function toApiError(response: Response): Promise<ApiError> {
  const problem = await response.json().catch(() => undefined)
  return new ApiError(response.status, problem?.detail ?? `Anfrage fehlgeschlagen (Status ${response.status}).`)
}

/**
 * Sends a request to the gateway, with the access token if the user is logged in.
 *
 * @param path relative path starting with /api
 * @param options method and body of the request
 * @returns the parsed response body
 */
export async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  const token = await getToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }
  if (options.body) {
    headers.set('Content-Type', 'application/json')
  }

  const response = await fetch(path, { ...options, headers })
  if (!response.ok) {
    throw await toApiError(response)
  }
  return response.status === 204 ? (undefined as T) : response.json()
}
