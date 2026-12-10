import { Link } from 'react-router-dom'
import { ThemeToggle } from './ThemeToggle'

export function Navbar() {
  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <Link className="brand" to="/" aria-label="UniConnect home">
          <span className="brand__mark" aria-hidden="true">
            U
          </span>
          <span className="brand__name">UniConnect</span>
        </Link>

        <nav className="navbar__links" aria-label="Main">
          <a href="#features">Features</a>
          <a href="#how-it-works">How it works</a>
        </nav>

        <div className="navbar__actions">
          <ThemeToggle />
          <Link className="btn btn--ghost" to="/login">
            Sign in
          </Link>
          <Link className="btn btn--primary" to="/register">
            Sign up
          </Link>
        </div>
      </div>
    </header>
  )
}
