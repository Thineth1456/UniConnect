import {
  apiRequest,
  clearSession,
  saveSession,
  type AuthSession,
} from './api'

interface SignInResponse extends AuthSession {
  message: string
}

export async function signIn(
  email: string,
  password: string,
): Promise<AuthSession> {
  const response = await apiRequest<SignInResponse>(
    '/auth/signin',
    {
      method: 'POST',
      body: JSON.stringify({
        email: email.trim().toLowerCase(),
        password,
      }),
    },
    false,
  )

  if (!response.token || !response.user?.id) {
    throw new Error('Invalid authentication response.')
  }

  const session: AuthSession = {
    token: response.token,
    user: {
      id: response.user.id,
      name: response.user.name,
      email: response.user.email,
      role: response.user.role,
      status: response.user.status,
    },
  }

  saveSession(session)

  return session
}

export function signOut(): void {
  clearSession()
}