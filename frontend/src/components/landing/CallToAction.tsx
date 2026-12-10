export function CallToAction() {
  return (
    <section className="section" aria-labelledby="cta-title">
      <div className="container">
        <div className="cta">
          <h2 id="cta-title">Ready to find work that fits your studies?</h2>
          <p>Join the UniConnect community and let opportunities come to you.</p>
          <div className="cta__actions">
            <a className="btn btn--inverse btn--lg" href="/register">
              Create your account
            </a>
            <a className="btn btn--outline-inverse btn--lg" href="/login">
              Sign in
            </a>
          </div>
        </div>
      </div>
    </section>
  )
}
