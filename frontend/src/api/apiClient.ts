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

/**
 * Sends a request to the gateway.
 * AK2, tests: apiClient.test.ts
 *
 * @param path relative path starting with /api
 * @param options method and body of the request
 * @returns the parsed response body
 */
export async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  // TODO: Send the request to the path with the given options and return the parsed JSON body.
  // TODO: Send the token from getToken as bearer token in the Authorization header, but only if there is one.
  // TODO: Set the Content-Type header to JSON if the request has a body.
  // TODO: Throw an ApiError with the status and the detail field of the body if the response is not successful.
  // TODO: Edge case: use a fallback message if the error response has no JSON body.
  // TODO: Edge case: return undefined if the response has status 204.
  return undefined as T
}
