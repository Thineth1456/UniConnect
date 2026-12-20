import { Link, NavLink, useNavigate } from 'react-router-dom'
import { getSession } from '../services/api'
import { signOut } from '../services/auth'
import { ChevronDownIcon } from './icons'
import { ThemeToggle } from './ThemeToggle'
import './AppNavbar.css'

const STUDENT_NAV_ITEMS = [
  { label: 'Dashboard', to: '/dashboard' },
  { label: 'Vacancies', to: '/vacancies' },
  { label: 'Timetable', to: '/timetable' },
  { label: 'Applications', to: '/applications' },
  { label: 'Referrals', to: '/referrals' },
]

const EMPLOYER_NAV_ITEMS = [
  { label: 'Dashboard', to: '/employer/dashboard' },
  { label: 'Vacancies', to: '/employer/vacancies' },
  { label: 'Applications', to: '/employer/applications' },
]

const ADMIN_NAV_ITEMS = [
  { label: 'Vacancy approvals', to: '/admin/vacancies' },
]

function getNavigation(role?: string) {
  switch (role) {
    case 'EMPLOYER':
      return EMPLOYER_NAV_ITEMS

    case 'ADMIN':
      return ADMIN_NAV_ITEMS

    default:
      return STUDENT_NAV_ITEMS.filter(
        (item) => item.to !== '/applications' || role === 'STUDENT',
      )
  }
}

export function AppNavbar() {
  const navigate = useNavigate()
  const session = getSession()
  const role = session?.user.role
  const navigation = getNavigation(role)

  const managementRole =
    role === 'EMPLOYER' || role === 'ADMIN'

  const initials = (session?.user.name || 'Guest')
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join('')

  function handleLogout() {
    signOut()
    navigate('/login', { replace: true })
  }

  function renderNavigation() {
    return navigation.map((item) => (
      <NavLink
        key={item.to}
        to={item.to}
        className={({ isActive }) =>
          isActive ? 'navbar__link--active' : undefined
        }
      >
        {item.label}
      </NavLink>
    ))
  }

  return (
    <header className="navbar role-app-navbar">
      <div className="container navbar__inner">
        <div className="app-navbar__left">
          <Link className="brand" to="/" aria-label="UniConnect home">
            <span className="brand__mark" aria-hidden="true">
              U
            </span>
            <span className="brand__name">UniConnect</span>
          </Link>

          <nav
            className="navbar__links"
            aria-label="App navigation"
          >
            {renderNavigation()}
          </nav>
        </div>

        <div className="navbar__actions">
          <ThemeToggle />

          {session ? (
            <button
              type="button"
              className="btn btn--secondary"
              onClick={handleLogout}
            >
              Sign out
            </button>
          ) : (
            <Link className="btn btn--secondary" to="/login">
              Sign in
            </Link>
          )}

          {!managementRole && (
            <button
              type="button"
              className="icon-btn icon-btn--round app-notification-button"
              aria-label="Notifications"
              title="Notifications"
            >
              <span aria-hidden="true">!</span>
            </button>
          )}

          {managementRole ? (
            <span
              className="avatar-menu"
              title={session?.user.name}
              aria-label={session?.user.name}
            >
              <span className="avatar-menu__circle">
                {initials}
              </span>
            </span>
          ) : (
            <Link
              className="avatar-menu"
              to="/profile"
              aria-label="Profile menu"
            >
              <span className="avatar-menu__circle" aria-hidden="true">
                {initials}
              </span>
              <ChevronDownIcon className="avatar-menu__chevron" />
            </Link>
          )}
        </div>
      </div>

      <nav
        className="app-navbar__mobile-links"
        aria-label="Mobile app navigation"
      >
        {renderNavigation()}
      </nav>
    </header>
  )
}