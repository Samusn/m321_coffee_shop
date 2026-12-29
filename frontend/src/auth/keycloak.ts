import Keycloak from 'keycloak-js'

const MIN_TOKEN_VALIDITY_SECONDS = 30

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL,
  realm: import.meta.env.VITE_KEYCLOAK_REALM,
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID,
})

let initialisation: Promise<boolean> | undefined

/**
 * Initialises Keycloak once and restores an existing login.
 *
 * @returns whether the user is logged in
 */
export function initAuth(): Promise<boolean> {
  initialisation ??= keycloak
    .init({
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    })
    .catch((cause) => {
      throw new Error('Die Anmeldung ist zurzeit nicht erreichbar.', { cause })
    })
  return initialisation
}

/** Redirects to the Keycloak login page. */
export async function login(): Promise<void> {
  await keycloak.login()
}

/** Logs the user out. */
export async function logout(): Promise<void> {
  await keycloak.logout({ redirectUri: `${window.location.origin}/` })
}

/**
 * Returns a valid access token and refreshes it if it expires soon.
 *
 * @returns the token, or undefined if nobody is logged in
 */
export async function getToken(): Promise<string | undefined> {
  if (!keycloak.authenticated) {
    return undefined
  }
  await keycloak.updateToken(MIN_TOKEN_VALIDITY_SECONDS)
  return keycloak.token
}

/**
 * Returns the Keycloak user ID, which is used as customer ID.
 *
 * @returns the user ID, or undefined if nobody is logged in
 */
export function getCustomerId(): string | undefined {
  return keycloak.subject
}
