import { Link, NavLink, useNavigate } from 'react-router-dom'
import { getSession } from '../services/api'
import { signOut } from '../services/auth'
import { ChevronDownIcon } from './icons'
import { ThemeToggle } from './ThemeToggle'

const NAV_ITEMS = [
  { label: 'Dashboard', to: '/dashboard' },
  { label: 'Vacancies', to: '/vacancies' },
  { label: 'Timetable', to: '/timetable' },
  { label: 'Applications', to: '/applications' },
  { label: 'Referrals', to: '/referrals' },
]

/**
 * Shared top navigation bar for authenticated app pages.
 */
export function AppNavbar() {
  const navigate = useNavigate()
  const session = getSession()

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

  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <div className="app-navbar__left">
          <Link className="brand" to="/" aria-label="UniConnect home">
            <span className="brand__mark" aria-hidden="true">
              U
            </span>
            <span className="brand__name">UniConnect</span>
          </Link>

          <nav className="navbar__links" aria-label="App navigation">
            {NAV_ITEMS.filter((item) => item.to !== '/applications' || session?.user.role === 'STUDENT').map((item) => (
              <NavLink
                key={item.label}
                to={item.to}
                className={({ isActive }) => (isActive ? 'navbar__link--active' : undefined)}
              >
                {item.label}
              </NavLink>
            ))}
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
          <button
            type="button"
            className="icon-btn icon-btn--round"
            aria-label="Notifications"
            title="Notifications"
          >
            <span aria-hidden="true">!</span>
          </button>
          <Link className="avatar-menu" to="/profile" aria-label="Profile menu">
            <span className="avatar-menu__circle" aria-hidden="true">
              {initials}
            </span>
            <ChevronDownIcon className="avatar-menu__chevron" />
          </Link>
        </div>
      </div>
    </header>
  )
}
