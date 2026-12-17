import { Link, NavLink } from 'react-router-dom'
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
            {NAV_ITEMS.map((item) => (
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
              NP
            </span>
            <ChevronDownIcon className="avatar-menu__chevron" />
          </Link>
        </div>
      </div>
    </header>
  )
}
