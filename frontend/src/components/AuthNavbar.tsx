import { Link } from 'react-router-dom'
import { ThemeToggle } from './ThemeToggle'

/**
 * Shared top navigation bar for authentication pages with brand link, theme toggle, and sign-in action.
 */
export function AuthNavbar() {
  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <Link className="brand" to="/" aria-label="UniConnect home">
          <span className="brand__mark" aria-hidden="true">
            U
          </span>
          <span className="brand__name">UniConnect</span>
        </Link>

        <div className="navbar__actions">
          <ThemeToggle />
          <Link className="btn btn--secondary" to="/login">
            Sign in
          </Link>
        </div>
      </div>
    </header>
  )
}
