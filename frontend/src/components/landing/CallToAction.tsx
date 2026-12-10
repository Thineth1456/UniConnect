import { Link } from 'react-router-dom'

export function CallToAction() {
  return (
    <section className="section" aria-labelledby="cta-title">
      <div className="container">
        <div className="cta">
          <h2 id="cta-title">Ready to find work that fits your studies?</h2>
          <p>Join the UniConnect community and let opportunities come to you.</p>
          <div className="cta__actions">
            <Link className="btn btn--inverse btn--lg" to="/register">
              Create your account
            </Link>
            <Link className="btn btn--outline-inverse btn--lg" to="/login">
              Sign in
            </Link>
          </div>
        </div>
      </div>
    </section>
  )
}
