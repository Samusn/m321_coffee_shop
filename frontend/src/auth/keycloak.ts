import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL,
  realm: import.meta.env.VITE_KEYCLOAK_REALM,
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID,
})

/**
 * Initialises Keycloak once.
 *
 * @returns whether the user is logged in
 */
export async function initAuth(): Promise<boolean> {
  // TODO: Initialise keycloak with PKCE method S256, without forcing the user to log in.
  // TODO: Edge case: React calls effects twice in development, but keycloak may only be initialised once.
  return false
}

/** Redirects to the Keycloak login page. */
export async function login(): Promise<void> {
  // TODO: Start the login of keycloak.
}

/** Logs the user out. */
export async function logout(): Promise<void> {
  // TODO: Start the logout of keycloak.
}

/**
 * Returns a valid access token.
 *
 * @returns the token, or undefined if nobody is logged in
 */
export async function getToken(): Promise<string | undefined> {
  // TODO: Refresh the token if it expires soon and return it.
  // TODO: Edge case: return undefined without a refresh if nobody is logged in.
  return undefined
}

/**
 * Returns the Keycloak user ID, which is used as customer ID.
 *
 * @returns the user ID, or undefined if nobody is logged in
 */
export function getCustomerId(): string | undefined {
  // TODO: Return the subject of the token.
  return undefined
}
