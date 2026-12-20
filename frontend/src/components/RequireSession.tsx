import type { ReactNode } from 'react'
import { Navigate } from 'react-router-dom'
import { getSession } from '../services/api'
import { getRoleHome } from '../services/roleRoutes'

interface RequireSessionProps {
  children: ReactNode
  role?: string
}

export function RequireSession({
  children,
  role,
}: RequireSessionProps) {
  const session = getSession()

  if (!session) {
    return <Navigate to="/login" replace />
  }

  if (role && session.user.role !== role) {
    return <Navigate to={getRoleHome(session.user.role)} replace />
  }

  return <>{children}</>
}