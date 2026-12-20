import { Navigate } from 'react-router-dom'
import { getSession } from '../services/api'
import { getRoleHome } from '../services/roleRoutes'
import StudentDashboardPage from '../pages/StudentDashboardPage'

export function DashboardEntry() {
  const session = getSession()

  if (!session) {
    return <Navigate to="/login" replace />
  }

  const destination = getRoleHome(session.user.role)

  if (destination !== '/dashboard') {
    return <Navigate to={destination} replace />
  }

  return <StudentDashboardPage />
}