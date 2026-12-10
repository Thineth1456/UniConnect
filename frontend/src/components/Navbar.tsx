import { ThemeToggle } from './ThemeToggle'

export function Navbar() {
  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <a className="brand" href="/" aria-label="UniConnect home">
          <span className="brand__mark" aria-hidden="true">
            U
          </span>
          <span className="brand__name">UniConnect</span>
        </a>

        <nav className="navbar__links" aria-label="Main">
          <a href="#features">Features</a>
          <a href="#how-it-works">How it works</a>
        </nav>

        <div className="navbar__actions">
          <ThemeToggle />
          <a className="btn btn--ghost" href="/login">
            Sign in
          </a>
          <a className="btn btn--primary" href="/register">
            Sign up
          </a>
        </div>
      </div>
    </header>
  )
}
