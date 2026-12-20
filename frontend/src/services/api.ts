export interface AuthSession {
  token: string
  user: {
    id: string
    name: string
    email: string
    role: string
    status: string
  }
}

const SESSION_KEY = 'uniconnect.auth'

export function getSession(): AuthSession | null {
  try {
    const raw = sessionStorage.getItem(SESSION_KEY)
    if (!raw) return null

    const session = JSON.parse(raw) as AuthSession

    if (!session.token || !session.user?.id || !session.user?.role) {
      return null
    }

    return session
  } catch {
    return null
  }
}

export function saveSession(session: AuthSession): void {
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(session))
}

export function clearSession(): void {
  sessionStorage.removeItem(SESSION_KEY)
}

export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
  authenticated = true,
): Promise<T> {
  const headers = new Headers(options.headers)

  headers.set('Accept', 'application/json')

  if (options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
  }

  if (authenticated) {
    const session = getSession()

    if (!session) {
      throw new ApiError(401, 'Please sign in to continue.')
    }

    headers.set('Authorization', `Bearer ${session.token}`)
  }

  const response = await fetch(`/api${path}`, {
    ...options,
    headers,
  })

  if (!response.ok) {
    if (response.status === 401 && authenticated) {
      clearSession()
    }

    let message = `Request failed (HTTP ${response.status}).`

    try {
      const body = await response.json()
      message = body.error || body.message || message
    } catch {
      // Use the default error message.
    }

    throw new ApiError(response.status, message)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return await response.json() as T
}